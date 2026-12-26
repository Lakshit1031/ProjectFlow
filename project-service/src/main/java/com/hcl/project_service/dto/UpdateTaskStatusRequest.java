package com.hcl.project_service.dto;

import com.hcl.project_service.enums.TaskStatus;
import jakarta.validation.constraints.*;

public record UpdateTaskStatusRequest(
        @NotNull TaskStatus status,
        @NotNull @PositiveOrZero Long version,
        @Size(max = 2000) String note
) {}
