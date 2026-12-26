package com.hcl.people_service.service;

import com.hcl.people_service.dto.*;
import java.util.List;

public interface EmployeeProfileService {

    List<UserResponse> getAllEmployees(Long callerId);

    EmployeeProfileResponse getProfile(Long callerId, Long employeeId);

    EmployeeProfileResponse updateProfile(Long callerId, Long employeeId, EmployeeProfileRequest request);
}
