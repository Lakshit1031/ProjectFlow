package com.hcl.project_service.repository;

import com.hcl.project_service.model.ProjectTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProjectTaskRepository extends JpaRepository<ProjectTask, Long> {
    List<ProjectTask> findByProject_IdOrderByIdDesc(Long projectId);
    List<ProjectTask> findByProject_IdAndAssigneeIdOrderByIdDesc(Long projectId, Long assigneeId);
    Optional<ProjectTask> findByProject_IdAndId(Long projectId, Long id);
}
