package com.hcl.project_service.model;

import jakarta.persistence.*;

@Entity
@Table(name = "project_members", indexes = @Index(name="idx_member_user", columnList="user_id"))
public class ProjectMember {
    @EmbeddedId
    private ProjectMemberId id;

    @MapsId("projectId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    protected ProjectMember() {}

    public ProjectMemberId getId() { return id; }
}
