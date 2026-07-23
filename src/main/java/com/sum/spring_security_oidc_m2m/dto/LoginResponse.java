package com.sum.spring_security_oidc_m2m.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

public record LoginResponse(
    String accessToken, 
    String refreshToken,
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    LocalDateTime expiresAt 
) {}
