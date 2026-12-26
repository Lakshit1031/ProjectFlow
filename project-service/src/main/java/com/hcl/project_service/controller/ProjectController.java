package com.hcl.project_service.controller;

import com.hcl.project_service.dto.CreateProjectRequest;
import com.hcl.project_service.dto.ProjectResponse;
import com.hcl.project_service.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return service.create(request, jwt.getTokenValue());
    }

    @GetMapping
    public List<ProjectResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.listVisible(jwt.getTokenValue());
    }
    @PatchMapping("/{projectId}/status")
    public ProjectResponse status(@PathVariable Long projectId, @Valid @RequestBody com.hcl.project_service.dto.UpdateProjectStatusRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return service.updateStatus(projectId,request,jwt.getTokenValue());
    }
}
