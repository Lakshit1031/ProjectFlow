package com.hcl.project_service.repository;

import com.hcl.project_service.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("select p from Project p where p.id in " +
           "(select m.id.projectId from ProjectMember m where m.id.userId = :userId) order by p.id desc")
    List<Project> findForEmployee(@Param("userId") Long userId);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id=:id")
    java.util.Optional<Project> lockById(@Param("id") Long id);

    List<Project> findAllByOrderByIdDesc();
    List<Project> findByManagerIdOrderByIdDesc(Long managerId);
}
