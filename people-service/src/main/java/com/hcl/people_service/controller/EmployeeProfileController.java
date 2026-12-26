package com.hcl.people_service.controller;

import com.hcl.people_service.dto.*;
import com.hcl.people_service.service.EmployeeProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeProfileController {

    private final EmployeeProfileService profileService;

    public EmployeeProfileController(
            EmployeeProfileService profileService) {

        this.profileService = profileService;
    }

    @PatchMapping("/{id}/profile")
    public ResponseEntity<EmployeeProfileResponse> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeProfileRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                profileService.updateProfile(
                        adminId, id, request
                )
        );
    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<EmployeeProfileResponse> getProfile(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                profileService.getProfile(adminId, id)
        );
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllEmployees(
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                profileService.getAllEmployees(adminId)
        );
    }
}