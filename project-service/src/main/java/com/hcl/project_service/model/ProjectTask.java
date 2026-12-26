package com.hcl.project_service.model;

import com.hcl.project_service.enums.TaskPriority;
import com.hcl.project_service.enums.TaskStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "project_tasks")
public class ProjectTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private Project project;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "assignee_id", nullable = false)
    private Long assigneeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.TODO;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "submission_note", length = 2000)
    private String submissionNote;

    @Column(name = "review_note", length = 2000)
    private String reviewNote;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Version
    private Long version;

    protected ProjectTask() {}

    public ProjectTask(Project project, String title, String description,
                       Long assigneeId, TaskPriority priority, LocalDate dueDate) {
        this.project = project;
        this.title = title;
        this.description = description;
        this.assigneeId = assigneeId;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Long getAssigneeId() { return assigneeId; }
    public TaskPriority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public String getSubmissionNote() { return submissionNote; }
    public String getReviewNote() { return reviewNote; }
    public Long getReviewedBy() { return reviewedBy; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public Long getVersion() { return version; }

    public void start() { status = TaskStatus.IN_PROGRESS; }

    public void submit(String note) {
        submissionNote = note;
        reviewNote = null;
        reviewedBy = null;
        reviewedAt = null;
        status = TaskStatus.IN_REVIEW;
    }

    public void review(boolean approved, String note, Long managerId) {
        reviewNote = note;
        reviewedBy = managerId;
        reviewedAt = LocalDateTime.now();
        status = approved ? TaskStatus.DONE : TaskStatus.IN_PROGRESS;
    }
}
