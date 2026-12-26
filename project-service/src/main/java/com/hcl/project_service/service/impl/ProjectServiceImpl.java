package com.hcl.project_service.service.impl;

import com.hcl.project_service.client.PeopleClient;
import com.hcl.project_service.dto.CreateProjectRequest;
import com.hcl.project_service.dto.ProjectResponse;
import com.hcl.project_service.model.Project;
import com.hcl.project_service.repository.ProjectRepository;
import com.hcl.project_service.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.springframework.http.HttpStatus.*;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final PeopleClient people;
    private final com.hcl.project_service.repository.ProjectTaskRepository tasks;

    public ProjectServiceImpl(ProjectRepository projects, PeopleClient people, com.hcl.project_service.repository.ProjectTaskRepository tasks) {
        this.projects = projects;
        this.people = people;
        this.tasks = tasks;
    }

    @Override
    public ProjectResponse create(CreateProjectRequest request, String token) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(BAD_REQUEST, "End date precedes start date");
        }
        var caller = people.current(token);
        if ("ROLE_ADMIN".equals(caller.role())) {
            people.requireManager(request.managerId(), token);
        } else if (!"ROLE_MANAGER".equals(caller.role())
                || !caller.id().equals(request.managerId())) {
            throw new ResponseStatusException(FORBIDDEN, "Manager must assign self");
        }

        // The repository performs its own transaction after the network calls.
        Project project = new Project(request.name().strip(), request.description(),
                request.managerId(), caller.id(), request.startDate(), request.endDate());
        return ProjectResponse.from(projects.save(project));
    }

    @Override
    public List<ProjectResponse> listVisible(String token) {
        var caller = people.current(token);
        List<Project> visible = switch (caller.role()) {
            case "ROLE_ADMIN" -> projects.findAllByOrderByIdDesc();
            case "ROLE_MANAGER" -> projects.findByManagerIdOrderByIdDesc(caller.id());
            case "ROLE_EMPLOYEE" -> projects.findForEmployee(caller.id());
            default -> List.of();
        };
        return visible.stream().map(ProjectResponse::from).toList();
    }
    @Override
    @org.springframework.transaction.annotation.Transactional
    public ProjectResponse updateStatus(Long id, com.hcl.project_service.dto.UpdateProjectStatusRequest request, String token) {
        var caller=people.current(token);
        var project=projects.lockById(id).orElseThrow(()->new ResponseStatusException(NOT_FOUND,"Project not found"));
        if(!"ROLE_MANAGER".equals(caller.role()) || !caller.id().equals(project.getManagerId()))
            throw new ResponseStatusException(FORBIDDEN,"Only the assigned manager can change project status");
        if(request.status()==com.hcl.project_service.enums.ProjectStatus.COMPLETED) {
            var rows=tasks.findByProject_IdOrderByIdDesc(id);
            if(rows.isEmpty() || rows.stream().anyMatch(t->t.getStatus()!=com.hcl.project_service.enums.TaskStatus.DONE))
                throw new ResponseStatusException(CONFLICT,"Complete and approve all tasks first");
        }
        project.setStatus(request.status());
        return ProjectResponse.from(projects.saveAndFlush(project));
    }
}
