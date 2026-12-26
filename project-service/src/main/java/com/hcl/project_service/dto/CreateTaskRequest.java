package com.hcl.project_service.dto;

import com.hcl.project_service.enums.TaskPriority;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateTaskRequest(
        @NotBlank @Size(max = 150) String title,
        @Size(max = 2000) String description,
        @NotNull @Positive Long assigneeId,
        @NotNull TaskPriority priority,
        @NotNull LocalDate dueDate
) {}
