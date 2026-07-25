package com.sum.spring_security_oidc_m2m.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.sum.spring_security_oidc_m2m.dto.LoginRequest;
import com.sum.spring_security_oidc_m2m.dto.RefreshRequest;
import com.sum.spring_security_oidc_m2m.dto.RegisterRequest;
import com.sum.spring_security_oidc_m2m.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final RSAKey rsaKey;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> getJwks() {
        // Exposes only the public components (modulus, exponent, kid, alg)
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
}
