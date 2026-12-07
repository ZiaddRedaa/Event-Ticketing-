package com.auth.auth.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(min = 3, max = 100) String name,
    @Pattern(regexp = "^01[0125][0-9]{8}$") String phone
) {}
