package com.hcl.people_service.config;

import com.hcl.people_service.service.SessionTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

public class SessionValidationFilter
        extends OncePerRequestFilter {

    private final SessionTokenService sessions;

    public SessionValidationFilter(SessionTokenService sessions) {
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication()
                instanceof JwtAuthenticationToken authentication) {

            final boolean current;

            try {
                current = sessions.isCurrent(authentication.getToken());
            } catch (RuntimeException e) {

                logger.error("Session validation unavailable", e);

                response.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE
                );

                return;
            }

            if (!current) {

                SecurityContextHolder.clearContext();

                response.setHeader(
                        "WWW-Authenticate",
                        "Bearer error=\"invalid_token\""
                );

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED
                );

                return;
            }
        }

        chain.doFilter(request, response);
    }
}