package com.hcl.people_service.service;

import com.hcl.people_service.dto.AccountAvatarRequest;
import com.hcl.people_service.dto.AccountAvatarResponse;

public interface AccountAvatarService {

    AccountAvatarResponse getAvatar(Long userId);

    AccountAvatarResponse updateAvatar(
            Long userId,
            AccountAvatarRequest request
    );

    void removeAvatar(Long userId);
}