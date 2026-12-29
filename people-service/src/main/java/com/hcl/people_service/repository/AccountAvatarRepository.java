package com.hcl.people_service.repository;

import com.hcl.people_service.model.AccountAvatar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountAvatarRepository
        extends JpaRepository<AccountAvatar, Long> {
}