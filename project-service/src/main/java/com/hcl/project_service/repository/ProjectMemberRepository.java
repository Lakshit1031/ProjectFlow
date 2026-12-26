package com.hcl.project_service.repository;

import com.hcl.project_service.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {
    @Query("select m.id.userId from ProjectMember m where m.id.projectId = :pid order by m.id.userId")
    List<Long> userIds(@Param("pid") Long projectId);

    // MySQL skips duplicate pairs and rechecks the manager at write time.
    @Transactional
    @Modifying
    @Query(value = """
        INSERT INTO project_members (project_id, user_id)
        SELECT p.id, :uid FROM projects p
        WHERE p.id = :pid AND p.manager_id = :manager
        ON DUPLICATE KEY UPDATE user_id = :uid
        """, nativeQuery = true)
    void add(@Param("pid") Long projectId, @Param("uid") Long userId, @Param("manager") Long managerId);
}
