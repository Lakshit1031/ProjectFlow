package com.hcl.project_service.service.impl;

import com.hcl.project_service.client.PeopleClient;
import com.hcl.project_service.model.ProjectMemberId;
import com.hcl.project_service.repository.*;
import com.hcl.project_service.service.ProjectMemberService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.springframework.http.HttpStatus.*;

@Service
public class ProjectMemberServiceImpl implements ProjectMemberService {
    private final ProjectRepository projects;
    private final ProjectMemberRepository members;
    private final PeopleClient people;

    public ProjectMemberServiceImpl(ProjectRepository projects,
            ProjectMemberRepository members, PeopleClient people) {
        this.projects = projects;
        this.members = members;
        this.people = people;
    }

    private Long authorize(Long projectId, String token, boolean write) {
        var caller = people.current(token);
        var project = projects.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        if ("ROLE_MANAGER".equals(caller.role()) && caller.id().equals(project.getManagerId()))
            return caller.id();
        if (!write && "ROLE_ADMIN".equals(caller.role())) return caller.id();
        throw new ResponseStatusException(FORBIDDEN);
    }

    @Override
    public void add(Long projectId, Long userId, String token) {
        Long manager = authorize(projectId, token, true);
        if (userId <= 0 || !people.eligible(userId, token))
            throw new ResponseStatusException(BAD_REQUEST, "Choose an active employee");
        members.add(projectId, userId, manager);
        if (!members.existsById(new ProjectMemberId(projectId, userId)))
            throw new ResponseStatusException(CONFLICT, "Project changed. Reload and retry.");
    }

    @Override
    public List<Long> list(Long projectId, String token) {
        authorize(projectId, token, false);
        return members.userIds(projectId);
    }
}
