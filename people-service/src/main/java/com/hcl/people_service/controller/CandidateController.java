package com.hcl.people_service.controller;

import com.hcl.people_service.enums.RoleName;
import com.hcl.people_service.repository.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@RestController
@RequestMapping("/internal/employees")
public class CandidateController {
    public record Skill(String name, int level) {}
    public record Candidate(Long id, String email, BigDecimal hourlyRate, BigDecimal weeklyCapacityHours, List<Skill> skills) {}
    private final UserRepository users;
    private final EmployeeProfileRepository profiles;
    private final EmployeeSkillRepository skills;
    public CandidateController(UserRepository users, EmployeeProfileRepository profiles, EmployeeSkillRepository skills) {
        this.users=users; this.profiles=profiles; this.skills=skills;
    }
    @GetMapping("/candidates")
    @Transactional(readOnly=true)
    public List<Candidate> candidates(@AuthenticationPrincipal Jwt jwt) {
        users.findById(Long.valueOf(jwt.getSubject()))
            .filter(u->u.isEnabled() && u.getRole().getName()==RoleName.ROLE_MANAGER)
            .orElseThrow(()->new ResponseStatusException(FORBIDDEN));
        return profiles.findAll().stream()
            .filter(p->p.getUser().isEnabled() && p.getUser().getRole().getName()==RoleName.ROLE_EMPLOYEE)
            .map(p->new Candidate(p.getUserId(),p.getUser().getEmail(),p.getHourlyRate(),p.getWeeklyCapacityHours(),
                skills.findById_UserId(p.getUserId()).stream().map(s->new Skill(s.getSkill().getName(),s.getLevel())).toList()))
            .toList();
    }
}
