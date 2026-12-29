package com.hcl.people_service.repository;

import com.hcl.people_service.model.AccountProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountProfileRepository
        extends JpaRepository<AccountProfile, Long> {
}