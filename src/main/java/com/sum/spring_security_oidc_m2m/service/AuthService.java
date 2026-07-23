package com.sum.spring_security_oidc_m2m.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sum.spring_security_oidc_m2m.dto.LoginRequest;
import com.sum.spring_security_oidc_m2m.dto.LoginResponse;
import com.sum.spring_security_oidc_m2m.dto.RegisterRequest;
import com.sum.spring_security_oidc_m2m.dto.RegisterResponse;
import com.sum.spring_security_oidc_m2m.entity.User;
import com.sum.spring_security_oidc_m2m.repository.UserRepository;
import com.sum.spring_security_oidc_m2m.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    public ResponseEntity<?> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email()))
            return new ResponseEntity<>("Email already exists", HttpStatus.CONFLICT);

        User user = new User();
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(true);

        User saved = userRepository.save(user);

        return new ResponseEntity<>(new RegisterResponse(saved.getId(), saved.getEmail()), HttpStatus.CREATED);
    }   

    public ResponseEntity<?> login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(userDetails);
        
        return new ResponseEntity<>(new LoginResponse(token), HttpStatus.OK);
    }
}
