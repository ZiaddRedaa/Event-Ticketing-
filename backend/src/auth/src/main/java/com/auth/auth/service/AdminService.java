package com.auth.auth.service;

import com.auth.auth.dto.AdminUserResponse;
import com.auth.auth.dto.RegisterRequest;
import com.auth.auth.entity.Role;
import com.auth.auth.entity.Status;
import com.auth.auth.entity.User;
import com.auth.auth.repo.UserRepository;

import jakarta.validation.Validator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AdminService {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminService.class);

    private final UserRepository repository;
    private final AuthService authService;
    private final Validator validator;

    public AdminService(
            UserRepository repository,
            AuthService authService,
            Validator validator
    ) {
        this.repository = repository;
        this.authService = authService;
        this.validator = validator;
    }

    // 1. Get all users with optional filters
    public Page<AdminUserResponse> listUsers(
            Role role,
            Status status,
            Pageable page
    ) {

        Page<User> users;

        if (role != null && status != null) {
            users = repository.findAllByRoleAndStatus(
                    role, status, page
            );

        } else if (role != null) {
            users = repository.findAllByRole(role, page);

        } else if (status != null) {
            users = repository.findAllByStatus(status, page);

        } else {
            users = repository.findAll(page);
        }

        return users.map(AdminUserResponse::from);
    }

    // 2. Create a new admin
    public AdminUserResponse createAdmin(
            RegisterRequest request,
            long adminId
    ) {

        checkAdmin(adminId);

        User admin = authService.registerAdmin(request);

        logger.info(
                "Admin {} created admin {}",
                adminId,
                admin.getId()
        );

        return AdminUserResponse.from(admin);
    }

    // 3. Create the first admin
    public void bootstrapFirstAdmin(RegisterRequest request) {

        if (repository.existsByRole(Role.ADMIN)) {
            return;
        }

        if (!validator.validate(request).isEmpty()) {
            throw new IllegalStateException(
                    "Invalid first admin settings"
            );
        }

        User admin = authService.registerAdmin(request);

        logger.info(
                "First admin created: {}",
                admin.getId()
        );
    }

    // 4. Change user role
    public AdminUserResponse changeRole(
            long userId,
            Role role,
            long adminId
    ) {

        checkAdmin(adminId);

        User user = findUser(userId);

        Role oldRole = user.getRole();

        if (oldRole == role) {
            return AdminUserResponse.from(user);
        }

        checkLastAdmin(user);

        if (role == Role.ADMIN &&
                user.getStatus() != Status.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Activate the account before promoting it to admin"
            );
        }

        user.setRole(role);

        user.setApprovedAt(null);
        user.setApprovedBy(null);

        if (role == Role.ORGANIZER) {

            if (user.getStatus() != Status.SUSPENDED &&
                    user.getStatus() != Status.REJECTED) {

                user.setStatus(Status.PENDING);
            }

        } else if (role == Role.CLIENT) {

            if (user.getStatus() == Status.PENDING) {

                user.setStatus(Status.ACTIVE);

            } else if (user.getStatus() == Status.REJECTED) {

                user.setStatus(Status.SUSPENDED);
            }
        }

        user.invalidateTokens();

        repository.save(user);

        logger.info(
                "Admin {} changed user {} role from {} to {}",
                adminId, userId, oldRole, role
        );

        return AdminUserResponse.from(user);
    }

    // 5. Change account status
    public AdminUserResponse changeStatus(
            long userId,
            Status status,
            long adminId
    ) {

        checkAdmin(adminId);

        User user = findUser(userId);

        if (user.getStatus() == status) {
            return AdminUserResponse.from(user);
        }

        if (user.getRole() != Role.ORGANIZER) {

            if (status == Status.PENDING ||
                    status == Status.REJECTED) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This status is reserved for organizers"
                );
            }
        }

        checkLastAdmin(user);

        updateStatus(user, status, adminId);

        return AdminUserResponse.from(user);
    }

    // 6. Approve organizer
    public void approveOrganizer(
            long organizerId,
            long adminId
    ) {

        checkAdmin(adminId);

        User user = findUser(organizerId);

        if (user.getRole() != Role.ORGANIZER) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is not an organizer"
            );
        }

        if (user.getStatus() != Status.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Organizer is not pending"
            );
        }

        updateStatus(user, Status.ACTIVE, adminId);
    }

    // 7. Update user status
    private void updateStatus(
            User user,
            Status status,
            long adminId
    ) {

        Status oldStatus = user.getStatus();

        if (user.getRole() == Role.ORGANIZER) {

            if (status == Status.ACTIVE &&
                    user.getApprovedBy() == null) {

                user.setApprovedAt(LocalDateTime.now());
                user.setApprovedBy(adminId);

            } else if (status == Status.PENDING ||
                    status == Status.REJECTED) {

                user.setApprovedAt(null);
                user.setApprovedBy(null);
            }
        }

        user.setStatus(status);

        user.invalidateTokens();

        repository.save(user);

        logger.info(
                "Admin {} changed user {} status from {} to {}",
                adminId, user.getId(), oldStatus, status
        );
    }

    // 8. Find user by ID
    private User findUser(long userId) {

        return repository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );
    }

    // 9. Check if the admin is active
    private void checkAdmin(long adminId) {

        User admin = repository.findById(adminId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "An active admin is required"
                        )
                );

        if (admin.getRole() != Role.ADMIN ||
                admin.getStatus() != Status.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "An active admin is required"
            );
        }
    }

    // 10. Prevent removing the last active admin
    private void checkLastAdmin(User user) {

        if (user.getRole() == Role.ADMIN &&
                user.getStatus() == Status.ACTIVE) {

            long activeAdmins =
                    repository.countByRoleAndStatus(
                            Role.ADMIN,
                            Status.ACTIVE
                    );

            if (activeAdmins <= 1) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "At least one active admin is required"
                );
            }
        }
    }
}