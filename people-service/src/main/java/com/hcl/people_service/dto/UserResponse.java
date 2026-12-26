package com.hcl.people_service.dto;

import com.hcl.people_service.enums.RoleName;

public record UserResponse(
        Long id,
        String email,
        RoleName role,
        boolean enabled
) {
}