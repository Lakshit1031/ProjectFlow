package com.hcl.people_service.service.impl;

import com.hcl.people_service.dto.ChangePasswordRequest;
import com.hcl.people_service.model.User;
import com.hcl.people_service.repository.UserRepository;
import com.hcl.people_service.service.AccountPasswordService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Service
public class AccountPasswordServiceImpl
        implements AccountPasswordService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AccountPasswordServiceImpl(
            UserRepository users,
            PasswordEncoder passwordEncoder) {

        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void changePassword(
            Long userId,
            ChangePasswordRequest request) {

        String currentPassword =
                request.currentPassword();

        String newPassword =
                request.newPassword();

        validatePasswordBytes(currentPassword);

        validatePasswordBytes(newPassword);

        User user = users.findByIdForUpdate(userId)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );

        // Verify the existing password.

        if (!passwordEncoder.matches(
                currentPassword,
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect"
            );
        }

        // Prevent reuse of the current password.

        if (passwordEncoder.matches(
                newPassword,
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from the current password"
            );
        }

        // Store the new password securely.

        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        // Invalidate every previously issued JWT session.

        user.invalidateSessions();

        users.saveAndFlush(user);
    }

    private void validatePasswordBytes(String password) {

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }
    }
}