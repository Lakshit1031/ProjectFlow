package com.hcl.project_service.controller;

import com.hcl.project_service.dto.*;
import com.hcl.project_service.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tasks")
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) { this.service = service; }

    @GetMapping
    public List<TaskResponse> list(@PathVariable Long projectId, @AuthenticationPrincipal Jwt jwt) {
        return service.list(projectId, jwt.getTokenValue());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@PathVariable Long projectId, @Valid @RequestBody CreateTaskRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return service.create(projectId, request, jwt.getTokenValue());
    }

    @PatchMapping("/{taskId}/status")
    public TaskResponse status(@PathVariable Long projectId, @PathVariable Long taskId,
                               @Valid @RequestBody UpdateTaskStatusRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return service.updateStatus(projectId, taskId, request, jwt.getTokenValue());
    }
}
