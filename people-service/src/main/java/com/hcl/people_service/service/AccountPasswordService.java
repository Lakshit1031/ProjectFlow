package com.hcl.people_service.service;

import com.hcl.people_service.dto.ChangePasswordRequest;

public interface AccountPasswordService {

    void changePassword(
            Long userId,
            ChangePasswordRequest request
    );
}