package com.hcl.people_service.repository;

import com.hcl.people_service.enums.RoleName;
import com.hcl.people_service.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}