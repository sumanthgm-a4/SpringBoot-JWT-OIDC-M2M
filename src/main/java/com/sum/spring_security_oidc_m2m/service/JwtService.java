package com.sum.spring_security_oidc_m2m.service;

import org.springframework.security.core.userdetails.UserDetails;

import com.sum.spring_security_oidc_m2m.security.CustomUserDetails;

public interface JwtService {
    String generateToken(CustomUserDetails user);
    String extractUsername(String token);
    boolean isTokenValid(String token, UserDetails user);
    boolean isExpired(String token);
}
