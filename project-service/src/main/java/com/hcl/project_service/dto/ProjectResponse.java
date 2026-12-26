package com.hcl.project_service.dto;

import com.hcl.project_service.enums.ProjectStatus;
import com.hcl.project_service.model.Project;
import java.time.LocalDate;

public record ProjectResponse(
        Long id, String name, String description, Long managerId,
        Long createdBy, LocalDate startDate, LocalDate endDate, ProjectStatus status
) {
    public static ProjectResponse from(Project p) {
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                p.getManagerId(), p.getCreatedBy(), p.getStartDate(),
                p.getEndDate(), p.getStatus());
    }
}
