
package com.hcl.apigateway.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UriComponentsBuilder;

public class SessionValidationFilter extends OncePerRequestFilter {

    private final LoadBalancerClient loadBalancer;
    private final RestClient people;

    public SessionValidationFilter(LoadBalancerClient loadBalancer) {

        this.loadBalancer = loadBalancer;

        var factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(4000);

        this.people = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication()
                instanceof JwtAuthenticationToken authentication) {

            try {

                ServiceInstance instance =
                        loadBalancer.choose("people-service");

                if (instance == null) {

                    response.sendError(
                            HttpServletResponse.SC_SERVICE_UNAVAILABLE
                    );

                    return;
                }

                var uri = UriComponentsBuilder
                        .fromUri(instance.getUri())
                        .path("/api/v1/users/me")
                        .build()
                        .toUri();

                people.get()
                        .uri(uri)
                        .headers(h -> h.setBearerAuth(
                                authentication.getToken().getTokenValue()
                        ))
                        .retrieve()
                        .toBodilessEntity();

            } catch (RestClientResponseException e) {

                int status = e.getStatusCode().value();

                if (status == 401 || status == 403) {

                    SecurityContextHolder.clearContext();

                    response.setHeader(
                            "WWW-Authenticate",
                            "Bearer error=\"invalid_token\""
                    );

                    response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED
                    );

                } else {

                    response.sendError(
                            HttpServletResponse.SC_SERVICE_UNAVAILABLE
                    );
                }

                return;

            } catch (RestClientException e) {

                response.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE
                );

                return;
            }
        }

        chain.doFilter(request, response);
    }
}
