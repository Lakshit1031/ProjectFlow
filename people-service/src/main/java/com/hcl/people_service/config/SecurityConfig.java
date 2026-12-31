
package com.hcl.people_service.config;

import com.hcl.people_service.service.SessionTokenService;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SessionTokenService sessions
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // Monitoring endpoints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/actuator/health",
                                "/actuator/prometheus"
                        ).permitAll()

                        // Frontend resources
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/index.html",
                                "/assets/**"
                        ).permitAll()

                        // Registration and login
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login"
                        ).permitAll()

                        // Current authenticated user and personal profile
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

                        // User administration
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/users"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/users/*/role",
                                "/api/v1/users/*/status"
                        ).hasRole("ADMIN")

                        // Skill management
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/skills"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/skills"
                        ).hasRole("ADMIN")

                        // Employee management
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/employees",
                                "/api/v1/employees/*/profile"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/employees/*/profile"
                        ).hasRole("ADMIN")

                        // Internal employee resource lookup
                        .requestMatchers(
                                HttpMethod.GET,
                                "/internal/employees/*/eligible",
                                "/internal/employees/candidates"
                        ).hasRole("MANAGER")

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        // Validate the session against the current database state.
        http.addFilterAfter(
                new SessionValidationFilter(sessions),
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
