package com.sum.spring_security_oidc_m2m.dto;

import java.util.UUID;

public record RegisterResponse(
    UUID id,
    String email
) {}
