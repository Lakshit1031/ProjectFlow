
package com.hcl.project_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @LoadBalanced RestClient.Builder peopleBuilder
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

                        // Project creation
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/projects"
                        ).hasAnyRole("ADMIN", "MANAGER")

                        // View projects
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/projects"
                        ).authenticated()

                        // Assign employees
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/projects/*/members/*"
                        ).hasRole("MANAGER")

                        // View project members
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/projects/*/members"
                        ).hasAnyRole("ADMIN", "MANAGER")

                        // Change project status
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/projects/*/status"
                        ).hasRole("MANAGER")

                        // View tasks
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/projects/*/tasks"
                        ).authenticated()

                        // Create tasks
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/projects/*/tasks"
                        ).hasRole("MANAGER")

                        // Update Kanban task status
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/projects/*/tasks/*/status"
                        ).hasAnyRole("MANAGER", "EMPLOYEE")

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        // Reject outdated user sessions.
        http.addFilterAfter(
                new SessionValidationFilter(peopleBuilder),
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
