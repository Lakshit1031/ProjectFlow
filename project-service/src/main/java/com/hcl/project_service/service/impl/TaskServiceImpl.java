package com.hcl.project_service.service.impl;

import com.hcl.project_service.client.PeopleClient;
import com.hcl.project_service.dto.*;
import com.hcl.project_service.enums.TaskStatus;
import com.hcl.project_service.model.*;
import com.hcl.project_service.repository.*;
import com.hcl.project_service.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import static org.springframework.http.HttpStatus.*;

@Service
public class TaskServiceImpl implements TaskService {
    private final ProjectTaskRepository tasks;
    private final ProjectRepository projects;
    private final ProjectMemberRepository members;
    private final PeopleClient people;

    public TaskServiceImpl(ProjectTaskRepository tasks, ProjectRepository projects,
                           ProjectMemberRepository members, PeopleClient people) {
        this.tasks = tasks;
        this.projects = projects;
        this.members = members;
        this.people = people;
    }

    private Project project(Long id) {
        return projects.findById(id).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "Project not found"));
    }

    private boolean owner(Project project, PeopleClient.Account account) {
        return "ROLE_MANAGER".equals(account.role()) && project.getManagerId().equals(account.id());
    }

    private boolean member(Long projectId, Long userId) {
        return members.existsById(new ProjectMemberId(projectId, userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> list(Long projectId, String token) {
        var caller = people.current(token);
        Project project = project(projectId);
        if ("ROLE_ADMIN".equals(caller.role()) || owner(project, caller)) {
            return tasks.findByProject_IdOrderByIdDesc(projectId).stream().map(TaskResponse::from).toList();
        }
        if ("ROLE_EMPLOYEE".equals(caller.role()) && member(projectId, caller.id())) {
            return tasks.findByProject_IdAndAssigneeIdOrderByIdDesc(projectId, caller.id())
                    .stream().map(TaskResponse::from).toList();
        }
        throw new ResponseStatusException(FORBIDDEN, "You cannot access this task board");
    }

    @Override
    @Transactional
    public TaskResponse create(Long projectId, CreateTaskRequest request, String token) {
        var caller = people.current(token);
        Project project = projects.lockById(projectId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Project not found"));
        if (!owner(project, caller))
            throw new ResponseStatusException(FORBIDDEN, "Only the assigned manager can create tasks");
        if (project.getStatus() == com.hcl.project_service.enums.ProjectStatus.COMPLETED ||
                project.getStatus() == com.hcl.project_service.enums.ProjectStatus.CANCELLED)
            throw new ResponseStatusException(CONFLICT, "Reopen this project before creating tasks");
        if (!member(projectId, request.assigneeId()) || !people.eligible(request.assigneeId(), token))
            throw new ResponseStatusException(BAD_REQUEST, "Choose an active employee in this project");
        if (request.dueDate().isBefore(project.getStartDate()) || request.dueDate().isAfter(project.getEndDate()))
            throw new ResponseStatusException(BAD_REQUEST, "Due date must be within the project dates");
        return TaskResponse.from(tasks.saveAndFlush(new ProjectTask(project, request.title().strip(),
                request.description(), request.assigneeId(), request.priority(), request.dueDate())));
    }

    @Override
    @Transactional
    public TaskResponse updateStatus(Long projectId, Long taskId, UpdateTaskStatusRequest request, String token) {
        var caller = people.current(token);
        Project project = project(projectId);
        boolean manager = owner(project, caller);
        boolean employee = "ROLE_EMPLOYEE".equals(caller.role()) && member(projectId, caller.id());
        if (!manager && !employee)
            throw new ResponseStatusException(FORBIDDEN, "You cannot change tasks in this project");

        ProjectTask task = tasks.findByProject_IdAndId(projectId, taskId).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "Task not found in this project"));
        if (employee && !task.getAssigneeId().equals(caller.id()))
            throw new ResponseStatusException(FORBIDDEN, "This task is assigned to another employee");
        if (!Objects.equals(task.getVersion(), request.version()))
            throw new ResponseStatusException(CONFLICT, "Task has changed. Refresh the board and try again");

        TaskStatus from = task.getStatus();
        TaskStatus to = request.status();
        String note = request.note() == null ? "" : request.note().strip();
        if (employee && from == TaskStatus.TODO && to == TaskStatus.IN_PROGRESS) {
            task.start();
        } else if (employee && from == TaskStatus.IN_PROGRESS && to == TaskStatus.IN_REVIEW) {
            if (note.isBlank())
                throw new ResponseStatusException(BAD_REQUEST, "Provide a work summary or evidence link");
            task.submit(note);
        } else if (manager && from == TaskStatus.IN_REVIEW && (to == TaskStatus.DONE || to == TaskStatus.IN_PROGRESS)) {
            if (to == TaskStatus.IN_PROGRESS && note.isBlank())
                throw new ResponseStatusException(BAD_REQUEST, "Provide a rejection reason");
            task.review(to == TaskStatus.DONE, note, caller.id());
        } else {
            throw new ResponseStatusException(FORBIDDEN, "This status change is not permitted");
        }
        return TaskResponse.from(tasks.saveAndFlush(task));
    }
}
