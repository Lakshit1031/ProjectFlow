package com.hcl.people_service.dto;

import com.hcl.people_service.enums.RoleName;

public record LoginResponse(
        Long id,
        String email,
        RoleName role,
        String token,
        String message
) {
}