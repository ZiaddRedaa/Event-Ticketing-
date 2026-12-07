package com.auth.auth.dto;

import com.auth.auth.entity.Role;
import com.auth.auth.entity.Status;
import com.auth.auth.entity.User;

public record ProfileResponse(long id, String name, String email, String phone, Role role, Status status) {
    public static ProfileResponse from(User user) {
        return new ProfileResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(),
            user.getRole(), user.getStatus());
    }
}
