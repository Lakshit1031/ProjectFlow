
package com.hcl.apigateway.config;

import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            LoadBalancerClient loadBalancer
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                jakarta.servlet.DispatcherType.ERROR
                        ).permitAll()

                        // Monitoring endpoints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/actuator/health",
                                "/actuator/prometheus"
                        ).permitAll()

                        // Frontend
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/index.html",
                                "/assets/**"
                        ).permitAll()

                        // Authentication
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login"
                        ).permitAll()

                        // Current user and personal account profile
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/users/me",
                                "/api/v1/users/me/profile",
                                "/api/v1/users/me/avatar",
                                "/api/v1/users/me/profile/skills"
                        ).authenticated()

                        .requestMatchers(HttpMethod.PUT,
                                "/api/v1/users/me/profile",
                                "/api/v1/users/me/password",
                                "/api/v1/users/me/avatar"
                        ).authenticated()

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/v1/users/me/avatar"
                        ).authenticated()

                        // Admin operations
                        .requestMatchers(
                                "/api/v1/users",
                                "/api/v1/users/**",
                                "/api/v1/skills",
                                "/api/v1/skills/**",
                                "/api/v1/employees",
                                "/api/v1/employees/**"
                        ).hasRole("ADMIN")

                        // Project operations
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/projects"
                        ).hasAnyRole("ADMIN", "MANAGER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/projects"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/projects/*/members/*"
                        ).hasRole("MANAGER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/projects/*/members"
                        ).hasAnyRole("ADMIN", "MANAGER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/projects/*/status"
                        ).hasRole("MANAGER")

                        // Task management
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/projects/*/tasks"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/projects/*/tasks"
                        ).hasRole("MANAGER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/projects/*/tasks/*/status"
                        ).hasAnyRole("MANAGER", "EMPLOYEE")

                        // Resource management
                        .requestMatchers(
                                "/api/v1/resources/**"
                        ).authenticated()

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        // Validate the user's current session.
        http.addFilterAfter(
                new SessionValidationFilter(loadBalancer),
                BearerTokenAuthenticationFilter.class
        );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }
}
