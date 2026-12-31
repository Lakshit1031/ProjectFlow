package com.hcl.people_service.controller;

import com.hcl.people_service.dto.AccountAvatarRequest;
import com.hcl.people_service.dto.AccountAvatarResponse;
import com.hcl.people_service.service.AccountAvatarService;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me/avatar")
public class AccountAvatarController {

    private final AccountAvatarService avatarService;

    public AccountAvatarController(
            AccountAvatarService avatarService) {

        this.avatarService = avatarService;
    }

    @GetMapping
    public ResponseEntity<AccountAvatarResponse> getAvatar(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(avatarService.getAvatar(userId));
    }

    @PutMapping
    public ResponseEntity<AccountAvatarResponse> updateAvatar(

            @AuthenticationPrincipal Jwt jwt,

            @Valid
            @RequestBody AccountAvatarRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        avatarService.updateAvatar(
                                userId,
                                request
                        )
                );
    }

    @DeleteMapping
    public ResponseEntity<Void> removeAvatar(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        avatarService.removeAvatar(userId);

        return ResponseEntity.noContent().build();
    }
}