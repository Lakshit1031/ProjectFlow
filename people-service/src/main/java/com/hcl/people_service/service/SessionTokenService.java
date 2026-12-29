package com.hcl.people_service.service;

import com.hcl.people_service.repository.UserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionTokenService {

    private final UserRepository users;

    public SessionTokenService(UserRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public boolean isCurrent(Jwt jwt) {

        final Long id;

        try {
            id = Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            return false;
        }

        return users.findById(id)
                .filter(user -> user.isEnabled())
                .filter(user ->
                        user.getRole().getName().name()
                                .equals(jwt.getClaimAsString("role"))
                )
                .filter(user ->
                        user.getSessionVersion()
                                .equals(jwt.getClaimAsString("session_version"))
                )
                .isPresent();
    }
}