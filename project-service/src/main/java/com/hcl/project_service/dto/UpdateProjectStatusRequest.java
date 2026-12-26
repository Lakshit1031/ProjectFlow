package com.hcl.project_service.dto;
import com.hcl.project_service.enums.ProjectStatus;
import jakarta.validation.constraints.NotNull;
public record UpdateProjectStatusRequest(@NotNull ProjectStatus status) {}
