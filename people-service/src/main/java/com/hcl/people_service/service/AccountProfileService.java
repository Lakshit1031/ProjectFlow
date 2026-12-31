package com.hcl.people_service.service;

import com.hcl.people_service.dto.AccountProfileRequest;
import com.hcl.people_service.dto.AccountProfileResponse;
import com.hcl.people_service.dto.EmployeeSkillResponse;

import java.util.List;

public interface AccountProfileService {

    AccountProfileResponse getProfile(Long userId);

    AccountProfileResponse updateProfile(
            Long userId,
            AccountProfileRequest request
    );

    List<EmployeeSkillResponse> getSkills(Long userId);
}