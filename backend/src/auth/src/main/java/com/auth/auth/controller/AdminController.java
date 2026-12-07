package com.auth.auth.controller;

import com.auth.auth.dto.AdminUserResponse;
import com.auth.auth.dto.RegisterRequest;
import com.auth.auth.entity.Role;
import com.auth.auth.entity.Status;
import com.auth.auth.service.AdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/users")
    public UserPage listUsers(
        @RequestParam(name = "role", required = false) Role role,
        @RequestParam(name = "status", required = false) Status status,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page or size");
        }
        var users = service.listUsers(role, status, PageRequest.of(page, size, Sort.by("id")));
        return new UserPage(users.getContent(), page, size, users.getTotalElements(), users.getTotalPages());
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUserResponse createAdmin(@Valid @RequestBody RegisterRequest request, @AuthenticationPrincipal Jwt jwt) {
        return service.createAdmin(request, Long.parseLong(jwt.getSubject()));
    }

    @PatchMapping("/users/{id}/role")
    public AdminUserResponse changeRole(
        @PathVariable("id") long id, @Valid @RequestBody ChangeRole request, @AuthenticationPrincipal Jwt jwt
    ) {
        return service.changeRole(id, request.role(), Long.parseLong(jwt.getSubject()));
    }

    @PatchMapping("/users/{id}/status")
    public AdminUserResponse changeStatus(
        @PathVariable("id") long id, @Valid @RequestBody ChangeStatus request, @AuthenticationPrincipal Jwt jwt
    ) {
        return service.changeStatus(id, request.status(), Long.parseLong(jwt.getSubject()));
    }

    @PatchMapping("/organizers/{id}/approve")
    public String approveOrganizer(@PathVariable("id") long id, @AuthenticationPrincipal Jwt jwt) {
        service.approveOrganizer(id, Long.parseLong(jwt.getSubject()));
        return "Organizer approved successfully";
    }

    public record ChangeRole(@NotNull Role role) {}

    public record ChangeStatus(@NotNull Status status) {}

    public record UserPage(List<AdminUserResponse> content, int page, int size, long totalElements, int totalPages) {}
}
