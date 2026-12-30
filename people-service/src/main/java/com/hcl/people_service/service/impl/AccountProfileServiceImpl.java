package com.hcl.people_service.service.impl;

import com.hcl.people_service.dto.AccountProfileRequest;
import com.hcl.people_service.dto.AccountProfileResponse;
import com.hcl.people_service.dto.EmployeeSkillResponse;

import com.hcl.people_service.enums.RoleName;

import com.hcl.people_service.model.AccountProfile;
import com.hcl.people_service.model.User;

import com.hcl.people_service.repository.AccountProfileRepository;
import com.hcl.people_service.repository.UserRepository;
import com.hcl.people_service.repository.EmployeeSkillRepository;

import com.hcl.people_service.service.AccountProfileService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class AccountProfileServiceImpl
        implements AccountProfileService {

    private final AccountProfileRepository profiles;
    private final UserRepository users;
    private final EmployeeSkillRepository employeeSkills;

    public AccountProfileServiceImpl(
            AccountProfileRepository profiles,
            UserRepository users,
            EmployeeSkillRepository employeeSkills) {

        this.profiles = profiles;
        this.users = users;
        this.employeeSkills = employeeSkills;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountProfileResponse getProfile(Long userId) {

        User user = activeUser(userId);

        return profiles.findById(userId)
                .map(this::response)
                .orElseGet(() -> new AccountProfileResponse(
                        user.getId(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                ));
    }

    @Override
    @Transactional
    public AccountProfileResponse updateProfile(
            Long userId,
            AccountProfileRequest request) {

        User user = activeUser(userId);

        AccountProfile profile = profiles.findById(userId)
                .orElseGet(() -> new AccountProfile(user));

        profile.setFullName(clean(request.fullName()));
        profile.setPhone(clean(request.phone()));
        profile.setLocation(clean(request.location()));
        profile.setDepartment(clean(request.department()));
        profile.setDesignation(clean(request.designation()));
        profile.setBio(clean(request.bio()));
        profile.setExperienceYears(request.experienceYears());

        return response(profiles.saveAndFlush(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeSkillResponse> getSkills(Long userId) {

        User user = activeUser(userId);

        if (user.getRole().getName() != RoleName.ROLE_EMPLOYEE) {
            return List.of();
        }

        return employeeSkills.findById_UserId(userId)
                .stream()
                .map(link -> new EmployeeSkillResponse(
                        link.getSkill().getId(),
                        link.getSkill().getName(),
                        link.getLevel()
                ))
                .sorted(
                        Comparator.comparing(
                                        EmployeeSkillResponse::level
                                ).reversed()
                                .thenComparing(
                                        EmployeeSkillResponse::skillName,
                                        String.CASE_INSENSITIVE_ORDER
                                )
                )
                .toList();
    }

    private User activeUser(Long userId) {

        return users.findById(userId)
                .filter(User::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Account unavailable"
                ));
    }

    private String clean(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();
    }

    private AccountProfileResponse response(
            AccountProfile profile) {

        return new AccountProfileResponse(
                profile.getUserId(),
                profile.getFullName(),
                profile.getPhone(),
                profile.getLocation(),
                profile.getDepartment(),
                profile.getDesignation(),
                profile.getBio(),
                profile.getExperienceYears()
        );
    }
}