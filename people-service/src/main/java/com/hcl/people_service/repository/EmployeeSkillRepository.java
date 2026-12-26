package com.hcl.people_service.repository;

import com.hcl.people_service.model.EmployeeSkill;
import com.hcl.people_service.model.EmployeeSkillId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeSkillRepository
        extends JpaRepository<EmployeeSkill, EmployeeSkillId> {

    List<EmployeeSkill> findById_UserId(Long userId);

    List<EmployeeSkill> findById_SkillId(Long skillId);
}