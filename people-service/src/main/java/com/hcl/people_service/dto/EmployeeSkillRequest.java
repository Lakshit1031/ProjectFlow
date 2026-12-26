package com.hcl.people_service.dto;

import jakarta.validation.constraints.*;

public record EmployeeSkillRequest(

        @NotNull(message = "Skill ID is required")
        @Positive(message = "Invalid skill ID")
        Long skillId,

        @NotNull(message = "Skill level is required")
        @Min(value = 1, message = "Minimum level is 1")
        @Max(value = 5, message = "Maximum level is 5")
        Integer level

) {
}