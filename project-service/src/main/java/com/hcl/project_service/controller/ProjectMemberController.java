package com.hcl.project_service.controller;

import com.hcl.project_service.service.ProjectMemberService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/members")
public class ProjectMemberController {
    private final ProjectMemberService service;

    public ProjectMemberController(ProjectMemberService service) {
        this.service = service;
    }

    @PutMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(@PathVariable Long projectId, @PathVariable Long userId,
                    @AuthenticationPrincipal Jwt jwt) {
        service.add(projectId, userId, jwt.getTokenValue());
    }

    @GetMapping
    public List<Long> list(@PathVariable Long projectId, @AuthenticationPrincipal Jwt jwt) {
        return service.list(projectId, jwt.getTokenValue());
    }
}
