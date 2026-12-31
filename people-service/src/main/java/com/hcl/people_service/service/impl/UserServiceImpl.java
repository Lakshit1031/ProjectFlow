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

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository users;
    private final RoleRepository roles;

    public UserServiceImpl(
            UserRepository users,
            RoleRepository roles) {
        this.users = users;
        this.roles = roles;
    }

    @Override
    @Transactional(readOnly = true)
    public void verifyAdmin(Long callerId) {
        User caller = findUser(callerId);
        if (!caller.isEnabled() || caller.getRole().getName() != RoleName.ROLE_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Active admin required");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long callerId) {
        User user = users.findById(callerId)
                .filter(User::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Account unavailable"));
        return response(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(Long callerId) {
        verifyAdmin(callerId);
        return users.findAll().stream().map(this::response).toList();
    }

    @Override
    @Transactional
    public UserResponse updateRole(
            Long callerId,
            Long targetId,
            RoleName role) {

        User user = editable(callerId, targetId);

        if (role != RoleName.ROLE_MANAGER &&
                role != RoleName.ROLE_EMPLOYEE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid role"
            );
        }

        if (user.getRole().getName() != role) {

            user.setRole(
                    roles.findByName(role).orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.INTERNAL_SERVER_ERROR,
                                    "Role missing"
                            )
                    )
            );

            user.invalidateSessions();
        }

        return response(users.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateStatus(
            Long callerId,
            Long targetId,
            boolean enabled) {

        User user = editable(callerId, targetId);

        if (user.isEnabled() != enabled) {
            user.setEnabled(enabled);
            user.invalidateSessions();
        }

        return response(users.save(user));
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private User editable(Long callerId, Long targetId) {

        verifyAdmin(callerId);

        User target = users.findByIdForUpdate(targetId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        if (callerId.equals(targetId)
                || target.getRole().getName() == RoleName.ROLE_ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Protected account"
            );
        }

        return target;
    }

    private UserResponse response(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRole().getName(), user.isEnabled());
    }
}
