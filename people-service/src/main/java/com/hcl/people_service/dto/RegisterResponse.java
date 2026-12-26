package com.hcl.people_service.dto;

import com.hcl.people_service.enums.RoleName;

public record RegisterResponse(
        Long id,
        String email,
        RoleName role,
        String message
) {
}