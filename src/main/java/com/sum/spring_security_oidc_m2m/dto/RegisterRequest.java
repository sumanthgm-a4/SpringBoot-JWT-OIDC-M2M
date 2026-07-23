package com.sum.spring_security_oidc_m2m.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
    @Email
    @NotBlank
    String email,

    @NotBlank
    String password
) {}
