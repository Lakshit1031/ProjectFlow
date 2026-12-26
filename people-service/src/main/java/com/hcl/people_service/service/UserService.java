package com.hcl.people_service.service;

import com.hcl.people_service.dto.*;
import java.util.List;
import com.hcl.people_service.enums.RoleName;

public interface UserService {

    void verifyAdmin(Long callerId);

    UserResponse getCurrentUser(Long callerId);

    List<UserResponse> getAllUsers(Long callerId);

    UserResponse updateRole(Long callerId, Long targetId, RoleName role);

    UserResponse updateStatus(Long callerId, Long targetId, boolean enabled);
}
