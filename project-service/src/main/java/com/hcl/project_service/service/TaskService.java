package com.hcl.project_service.service;

import com.hcl.project_service.dto.*;
import java.util.List;

public interface TaskService {
    List<TaskResponse> list(Long projectId, String token);
    TaskResponse create(Long projectId, CreateTaskRequest request, String token);
    TaskResponse updateStatus(Long projectId, Long taskId, UpdateTaskStatusRequest request, String token);
}
