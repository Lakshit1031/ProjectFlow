package com.hcl.project_service.dto;

import com.hcl.project_service.enums.*;
import com.hcl.project_service.model.ProjectTask;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id, Long projectId, String title, String description, Long assigneeId,
        TaskPriority priority, TaskStatus status, LocalDate dueDate, String submissionNote,
        String reviewNote, Long reviewedBy, LocalDateTime reviewedAt, Long version
) {
    public static TaskResponse from(ProjectTask task) {
        return new TaskResponse(task.getId(), task.getProject().getId(), task.getTitle(),
                task.getDescription(), task.getAssigneeId(), task.getPriority(), task.getStatus(),
                task.getDueDate(), task.getSubmissionNote(), task.getReviewNote(),
                task.getReviewedBy(), task.getReviewedAt(), task.getVersion());
    }
}
