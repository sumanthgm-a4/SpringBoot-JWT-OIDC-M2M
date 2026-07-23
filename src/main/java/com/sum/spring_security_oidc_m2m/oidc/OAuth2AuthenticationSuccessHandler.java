package com.sum.spring_security_oidc_m2m.oidc;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.sum.spring_security_oidc_m2m.dto.LoginResponse;
import com.sum.spring_security_oidc_m2m.entity.AuthProvider;
import com.sum.spring_security_oidc_m2m.entity.RefreshToken;
import com.sum.spring_security_oidc_m2m.entity.User;
import com.sum.spring_security_oidc_m2m.repository.UserRepository;
import com.sum.spring_security_oidc_m2m.security.CustomUserDetails;
import com.sum.spring_security_oidc_m2m.service.JwtService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        OidcUser oidcUser =
                (OidcUser) authentication.getPrincipal();

        User user =
                userRepository.findByProviderAndProviderUserId(
                                AuthProvider.GOOGLE,
                                oidcUser.getSubject())
                        .orElseThrow();

        CustomUserDetails principal =
                new CustomUserDetails(user);

        String accessToken =
                jwtService.generateToken(principal);

        RefreshToken refreshToken =
                jwtService.generateAndPersistRefreshToken(user);

        LoginResponse loginResponse = new LoginResponse(
            accessToken, 
            refreshToken.getRefreshToken(), 
            LocalDateTime.ofInstant(refreshToken.getExpiresAt(), ZoneId.of("Asia/Kolkata"))
        );

        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_OK);

        objectMapper.writeValue(response.getOutputStream(), loginResponse);
    }

}
