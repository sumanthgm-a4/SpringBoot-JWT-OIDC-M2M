package com.sum.spring_security_oidc_m2m.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jwt.proc.ExpiredJWTException;
import com.sum.spring_security_oidc_m2m.dto.LoginRequest;
import com.sum.spring_security_oidc_m2m.dto.LoginResponse;
import com.sum.spring_security_oidc_m2m.dto.RefreshRequest;
import com.sum.spring_security_oidc_m2m.dto.RegisterRequest;
import com.sum.spring_security_oidc_m2m.dto.RegisterResponse;
import com.sum.spring_security_oidc_m2m.entity.AuthProvider;
import com.sum.spring_security_oidc_m2m.entity.RefreshToken;
import com.sum.spring_security_oidc_m2m.entity.User;
import com.sum.spring_security_oidc_m2m.repository.RefreshTokenRepository;
import com.sum.spring_security_oidc_m2m.repository.UserRepository;
import com.sum.spring_security_oidc_m2m.security.CustomUserDetails;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    @Transactional
    public ResponseEntity<?> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email()))
            return new ResponseEntity<>("Email already exists", HttpStatus.CONFLICT);

        User user = new User();
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setProvider(AuthProvider.LOCAL);
        user.setEnabled(true);

        User saved = userRepository.save(user);

        return new ResponseEntity<>(new RegisterResponse(saved.getId(), saved.getEmail()), HttpStatus.CREATED);
    }   

    @Transactional
    public ResponseEntity<?> login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(userDetails);
        RefreshToken refreshTokenEntity = jwtService.generateAndPersistRefreshToken(userDetails.getUser());
        String refreshToken = refreshTokenEntity.getRefreshToken();
        LocalDateTime expirationDateTime = LocalDateTime.ofInstant(refreshTokenEntity.getExpiresAt(), 
            ZoneId.of("Asia/Kolkata"));
        
        return new ResponseEntity<>(new LoginResponse(token, refreshToken, expirationDateTime), HttpStatus.OK);
    }

    @Transactional
    public ResponseEntity<?> refresh(RefreshRequest request) throws BadCredentialsException {
        RefreshToken refreshTokenEntity = refreshTokenRepository.findByRefreshToken(request.refreshToken())
            .orElseThrow(() -> new BadCredentialsException("Refresh token not found"));

        if (refreshTokenEntity.isRevoked())
            throw new BadCredentialsException("Refresh token is revoked");

        if (refreshTokenEntity.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshTokenEntity);
            throw new BadCredentialsException("Refresh token is expired");
        }

        CustomUserDetails userDetails = new CustomUserDetails(refreshTokenEntity.getUser());

        refreshTokenEntity.setRevoked(true);
        refreshTokenRepository.save(refreshTokenEntity);

        String token = jwtService.generateToken(userDetails);
        RefreshToken newRefreshTokenEntity = jwtService.generateAndPersistRefreshToken(userDetails.getUser());
        String newRefreshToken = newRefreshTokenEntity.getRefreshToken();
        LocalDateTime expirationDateTime = LocalDateTime.ofInstant(newRefreshTokenEntity.getExpiresAt(), 
            ZoneId.of("Asia/Kolkata"));
        
        return new ResponseEntity<>(new LoginResponse(token, newRefreshToken, expirationDateTime), HttpStatus.OK);
    }
}
