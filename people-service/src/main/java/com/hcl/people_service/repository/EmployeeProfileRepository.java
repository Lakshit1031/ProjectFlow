package com.hcl.people_service.repository;

import com.hcl.people_service.model.EmployeeProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeProfileRepository
        extends JpaRepository<EmployeeProfile, Long> {

}