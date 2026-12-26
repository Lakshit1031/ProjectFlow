package com.hcl.project_service.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateProjectRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 2000) String description,
        @NotNull @Positive Long managerId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {}
