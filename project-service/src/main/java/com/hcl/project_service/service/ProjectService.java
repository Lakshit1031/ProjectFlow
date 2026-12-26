package com.hcl.project_service.service;

import com.hcl.project_service.dto.CreateProjectRequest;
import com.hcl.project_service.dto.ProjectResponse;
import java.util.List;

public interface ProjectService {
    ProjectResponse create(CreateProjectRequest request, String token);
    List<ProjectResponse> listVisible(String token);
    ProjectResponse updateStatus(Long id, com.hcl.project_service.dto.UpdateProjectStatusRequest request, String token);
}
