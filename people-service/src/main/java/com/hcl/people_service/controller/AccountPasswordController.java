package com.hcl.people_service.controller;

import com.hcl.people_service.dto.ChangePasswordRequest;
import com.hcl.people_service.service.AccountPasswordService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me/password")
public class AccountPasswordController {

    private final AccountPasswordService passwordService;

    public AccountPasswordController(
            AccountPasswordService passwordService) {

        this.passwordService = passwordService;
    }

    @PutMapping
    public ResponseEntity<Void> changePassword(

            @AuthenticationPrincipal Jwt jwt,

            @Valid
            @RequestBody ChangePasswordRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        passwordService.changePassword(
                userId,
                request
        );

        return ResponseEntity.noContent().build();
    }
}