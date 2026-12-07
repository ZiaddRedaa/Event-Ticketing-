package com.auth.auth.dto; 

import jakarta.validation.constraints.*;

public record RegisterRequest(

    @NotBlank
    @Size(min = 3, max = 100)
    String name,

    @NotBlank
    @Email
    @Size(max = 254)
    String email,

    @NotBlank
    @Pattern(regexp = "^01[0125][0-9]{8}$")
    String phone,

    @NotBlank
    @Size(min = 8, max = 72)
    String password

) {}