package com.hcl.people_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record EmployeeProfileRequest(

        @NotNull(message = "Hourly rate is required")
        @DecimalMin(value = "0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal hourlyRate,

        @NotNull(message = "Weekly capacity is required")
        @DecimalMin(value = "0.00")
        @DecimalMax(value = "168.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal weeklyCapacityHours,

        @NotNull(message = "Skills list is required")
        List<@NotNull @Valid EmployeeSkillRequest> skills

) {
}