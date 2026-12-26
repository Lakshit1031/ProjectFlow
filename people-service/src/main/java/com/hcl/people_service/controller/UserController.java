package com.hcl.people_service.controller;

import com.hcl.people_service.dto.UserResponse;
import com.hcl.people_service.service.UserService;
import com.hcl.people_service.dto.UpdateRoleRequest;
import jakarta.validation.Valid;
import com.hcl.people_service.dto.UpdateStatusRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(userService.getCurrentUser(userId));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                userService.getAllUsers(adminId)
        );
    }
    @PatchMapping("/{id}/role")
    public ResponseEntity<UserResponse> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                userService.updateRole(adminId, id, request.getRole())
        );
    }
    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                userService.updateStatus(adminId, id, request.getEnabled())
        );
    }
}
