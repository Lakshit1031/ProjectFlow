package com.hcl.people_service.service.impl;

import com.hcl.people_service.dto.*;
import java.util.List;
import com.hcl.people_service.model.*;
import com.hcl.people_service.repository.*;
import com.hcl.people_service.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SkillServiceImpl implements SkillService {
    private final SkillRepository skills;
    private final UserService userService;

    public SkillServiceImpl(
            SkillRepository skills,
            UserService userService) {
        this.skills = skills;
        this.userService = userService;
    }

    @Override
    @Transactional
    public SkillResponse createSkill(Long callerId, String name) {
        userService.verifyAdmin(callerId);
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill name required");
        }
        String normalized = name.strip();
        if (skills.existsByNameIgnoreCase(normalized)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Skill already exists");
        }
        Skill skill = skills.saveAndFlush(new Skill(normalized));
        return new SkillResponse(skill.getId(), skill.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponse> getAllSkills(Long callerId) {
        userService.verifyAdmin(callerId);
        return skills.findAll().stream()
                .map(skill -> new SkillResponse(skill.getId(), skill.getName())).toList();
    }
}
