package com.sum.spring_security_oidc_m2m.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;

import com.sum.spring_security_oidc_m2m.entity.RefreshToken;
import com.sum.spring_security_oidc_m2m.entity.User;
import com.sum.spring_security_oidc_m2m.security.CustomUserDetails;

public interface JwtService {
    String generateToken(CustomUserDetails user);
    RefreshToken generateAndPersistRefreshToken(User user);
    String extractUsername(String token);
    boolean isTokenValid(String token, UserDetails user);
    boolean isExpired(String token);
    String generateServiceToken(String serviceName, List<String> scopes);
}
