package com.sum.spring_security_oidc_m2m.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
    @NotBlank
    String refreshToken 
) {}