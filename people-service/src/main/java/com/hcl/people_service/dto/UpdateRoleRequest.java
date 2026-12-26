package com.hcl.people_service.dto;

import com.hcl.people_service.enums.RoleName;
import jakarta.validation.constraints.NotNull;

public class UpdateRoleRequest {

    @NotNull(message = "Role is required")
    private RoleName role;

    public UpdateRoleRequest() {
    }

    public RoleName getRole() {
        return role;
    }

    public void setRole(RoleName role) {
        this.role = role;
    }
}