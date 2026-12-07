package com.auth.auth.dto;

import com.auth.auth.entity.Role;
import com.auth.auth.entity.Status;
import com.auth.auth.entity.User;

import java.time.LocalDateTime;

public record AdminUserResponse(
    long id, String name, String email, String phone, Role role, Status status,
    LocalDateTime approvedAt, Long approvedBy
) {
    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(),
            user.getRole(), user.getStatus(), user.getApprovedAt(), user.getApprovedBy());
    }
}
