package com.hcl.people_service.dto;

import java.math.BigDecimal;
import java.util.List;

public record EmployeeProfileResponse(
        Long userId,
        String email,
        BigDecimal hourlyRate,
        BigDecimal weeklyCapacityHours,
        List<EmployeeSkillResponse> skills
) {
}