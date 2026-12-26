package com.hcl.people_service.controller;

import com.hcl.people_service.enums.RoleName;
import com.hcl.people_service.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@RestController
@RequestMapping("/internal/employees")
public class EligibilityController {
    private final UserRepository users;

    public EligibilityController(UserRepository users) {
        this.users = users;
    }

    // Only disclose whether the given ID can be added to a project.
    @GetMapping("/{id}/eligible")
    @Transactional(readOnly = true)
    public boolean eligible(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        users.findById(Long.valueOf(jwt.getSubject()))
                .filter(u -> u.isEnabled() && u.getRole().getName() == RoleName.ROLE_MANAGER)
                .orElseThrow(() -> new ResponseStatusException(FORBIDDEN));
        return users.findById(id)
                .filter(u -> u.isEnabled() && u.getRole().getName() == RoleName.ROLE_EMPLOYEE)
                .isPresent();
    }
}
