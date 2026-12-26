package com.hcl.people_service.dto;

public record EmployeeSkillResponse(
        Long skillId,
        String skillName,
        Integer level
) {
}