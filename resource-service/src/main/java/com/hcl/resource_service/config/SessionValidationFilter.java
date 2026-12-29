package com.hcl.resource_service.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.filter.OncePerRequestFilter;

public class SessionValidationFilter
        extends OncePerRequestFilter {

    private final RestClient people;

    public SessionValidationFilter(RestClient.Builder builder) {

        this.people = builder.clone()
                .baseUrl("http://people-service")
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

                people.get()
                        .uri("/api/v1/users/me")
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