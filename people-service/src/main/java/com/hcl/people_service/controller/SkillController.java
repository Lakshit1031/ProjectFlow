package com.hcl.people_service.controller;

import com.hcl.people_service.dto.SkillRequest;
import com.hcl.people_service.dto.SkillResponse;
import com.hcl.people_service.service.SkillService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @PostMapping
    public ResponseEntity<SkillResponse> createSkill(
            @Valid @RequestBody SkillRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        SkillResponse response =
                skillService.createSkill(adminId, request.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<SkillResponse>> getAllSkills(
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                skillService.getAllSkills(adminId)
        );
    }
}
