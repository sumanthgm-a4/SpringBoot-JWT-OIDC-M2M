package com.sum.spring_security_oidc_m2m.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sum.spring_security_oidc_m2m.service.JwtService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthM2MController {

    private final JwtService jwtService;

    @PostMapping("/v1/m2m/token")
    public Map<String, String> issueM2MToken(
            @RequestParam String clientId,
            @RequestParam String clientSecret) {
        
        // Enterprise validation pattern (validate against database or configuration properties)
        if (!"sample_protected_downstream".equals(clientId) || !"super-secret-system-key-123".equals(clientSecret)) {
            throw new BadCredentialsException("Invalid machine-to-machine application credentials");
        }

        // Define specific system permissions/scopes for this calling microservice
        List<String> allowedScopes = List.of("internal:read", "internal:write");
        
        String m2mJwt = jwtService.generateServiceToken(clientId, allowedScopes);

        return Map.of(
                "access_token", m2mJwt,
                "token_type", "Bearer",
                "expires_in", "3600" // 1 hour
        );
    }
}
