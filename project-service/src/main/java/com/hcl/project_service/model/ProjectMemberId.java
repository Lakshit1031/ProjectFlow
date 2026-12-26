package com.hcl.project_service.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ProjectMemberId implements Serializable {
    @Column(name = "project_id")
    private Long projectId;
    @Column(name = "user_id")
    private Long userId;

    protected ProjectMemberId() {}

    public ProjectMemberId(Long projectId, Long userId) {
        this.projectId = projectId;
        this.userId = userId;
    }

    public Long getProjectId() { return projectId; }
    public Long getUserId() { return userId; }

    @Override
    public boolean equals(Object other) {
        return other instanceof ProjectMemberId key
                && Objects.equals(projectId, key.projectId)
                && Objects.equals(userId, key.userId);
    }

    @Override
    public int hashCode() { return Objects.hash(projectId, userId); }
}
