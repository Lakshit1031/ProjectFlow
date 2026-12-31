package com.hcl.people_service.controller;

import com.hcl.people_service.dto.AccountProfileRequest;
import com.hcl.people_service.dto.AccountProfileResponse;
import com.hcl.people_service.dto.EmployeeSkillResponse;

import com.hcl.people_service.service.AccountProfileService;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/me/profile")
public class AccountProfileController {

    private final AccountProfileService profileService;

    public AccountProfileController(
            AccountProfileService profileService) {

        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<AccountProfileResponse> getProfile(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                profileService.getProfile(userId)
        );
    }

    @PutMapping
    public ResponseEntity<AccountProfileResponse> updateProfile(
            @Valid @RequestBody AccountProfileRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                profileService.updateProfile(userId, request)
        );
    }

    @GetMapping("/skills")
    public ResponseEntity<List<EmployeeSkillResponse>> getSkills(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(profileService.getSkills(userId));
    }
}