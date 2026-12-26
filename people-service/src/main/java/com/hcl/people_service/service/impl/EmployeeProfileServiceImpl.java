package com.hcl.people_service.service.impl;

import com.hcl.people_service.dto.*;
import java.util.List;
import com.hcl.people_service.enums.RoleName;
import com.hcl.people_service.model.*;
import com.hcl.people_service.repository.*;
import com.hcl.people_service.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class EmployeeProfileServiceImpl implements EmployeeProfileService {
    private final UserService userService;
    private final UserRepository users;
    private final EmployeeProfileRepository profiles;
    private final SkillRepository skills;
    private final EmployeeSkillRepository assignments;

    public EmployeeProfileServiceImpl(
            UserService userService,
            UserRepository users,
            EmployeeProfileRepository profiles,
            SkillRepository skills,
            EmployeeSkillRepository assignments) {
        this.userService = userService;
        this.users = users;
        this.profiles = profiles;
        this.skills = skills;
        this.assignments = assignments;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllEmployees(Long callerId) {
        userService.verifyAdmin(callerId);
        return users.findAll().stream()
                .filter(u -> u.getRole().getName() == RoleName.ROLE_EMPLOYEE)
                .map(u -> new UserResponse(u.getId(), u.getEmail(), u.getRole().getName(), u.isEnabled()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeProfileResponse getProfile(Long callerId, Long employeeId) {
        userService.verifyAdmin(callerId);
        User user = employee(employeeId);
        EmployeeProfile profile = profiles.findById(employeeId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
        return response(user, profile);
    }

    @Override
    @Transactional
    public EmployeeProfileResponse updateProfile(Long callerId, Long employeeId, EmployeeProfileRequest request) {
        userService.verifyAdmin(callerId);
        User user = employee(employeeId);
        if (!user.isEnabled()) {
            throw bad("Employee account is disabled");
        }
        if (request.hourlyRate() == null || request.hourlyRate().signum() < 0
                || request.weeklyCapacityHours() == null || request.weeklyCapacityHours().signum() < 0
                || request.skills() == null) {
            throw bad("Provide nonnegative rate, capacity and a complete skills list");
        }
        Map<Long, Integer> levels = new LinkedHashMap<>();
        Map<Long, Skill> selected = new LinkedHashMap<>();
        for (var item : request.skills()) {
            if (item == null || item.skillId() == null || item.level() == null
                    || item.level() < 1 || item.level() > 5) {
                throw bad("Provide a skill ID and level from 1 to 5");
            }
            Long id = item.skillId();
            if (levels.putIfAbsent(id, item.level()) != null) {
                throw bad("Duplicate skill: " + id);
            }
            selected.put(id, skills.findById(id).orElseThrow(() -> bad("Skill not found: " + id)));
        }
        EmployeeProfile profile = profiles.findById(employeeId)
                .orElseGet(() -> new EmployeeProfile(user, request.hourlyRate(), request.weeklyCapacityHours()));
        profile.setHourlyRate(request.hourlyRate());
        profile.setWeeklyCapacityHours(request.weeklyCapacityHours());
        EmployeeProfile saved = profiles.saveAndFlush(profile);
        
        // Retain and update matching rows. Only new IDs remain in levels afterwards.
        for (EmployeeSkill link : assignments.findById_UserId(employeeId)) {
            Integer level = levels.remove(link.getSkill().getId());
            if (level == null) {
                assignments.delete(link);
            } else {
                link.setLevel(level);
            }
        }
        levels.forEach((id, level) ->
                assignments.save(new EmployeeSkill(saved, selected.get(id), level)));
        assignments.flush();
        return response(user, saved);
    }

    private User employee(Long id) {
        User user = users.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        if (user.getRole().getName() != RoleName.ROLE_EMPLOYEE) {
            throw bad("User is not an employee");
        }
        return user;
    }

    private EmployeeProfileResponse response(User user, EmployeeProfile profile) {
        var links = assignments.findById_UserId(user.getId()).stream()
                .map(link -> new EmployeeSkillResponse(link.getSkill().getId(),
                        link.getSkill().getName(), link.getLevel()))
                .toList();
        return new EmployeeProfileResponse(user.getId(), user.getEmail(),
                profile.getHourlyRate(), profile.getWeeklyCapacityHours(), links);
    }

    private ResponseStatusException bad(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
