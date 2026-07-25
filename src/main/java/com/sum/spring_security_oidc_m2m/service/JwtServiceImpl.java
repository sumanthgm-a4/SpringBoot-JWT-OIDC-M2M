package com.sum.spring_security_oidc_m2m.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sum.spring_security_oidc_m2m.entity.RefreshToken;
import com.sum.spring_security_oidc_m2m.entity.User;
import com.sum.spring_security_oidc_m2m.repository.RefreshTokenRepository;
import com.sum.spring_security_oidc_m2m.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    private final RefreshTokenRepository refreshTokenRepository;

    // Inject the asymmetric cryptographic components from your RSAKeyConfig
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final RSAKey rsaKey;

    // @Override
    // public String generateToken(CustomUserDetails user) {
    //     return generateToken(
    //         user,
    //         Duration.ofMillis(expiration),
    //         "access");
    // }

    // private String generateToken(CustomUserDetails user, Duration validity, String tokenType) {
    //     Instant now = Instant.now();

    //     List<String> roles = user.getAuthorities()
    //             .stream()
    //             .map(GrantedAuthority::getAuthority)
    //             .toList();

    //     JWTClaimsSet claims = new JWTClaimsSet.Builder()
    //             .subject(user.getUsername())
    //             .issuer(issuer)
    //             .issueTime(Date.from(now))
    //             .expirationTime(Date.from(now.plus(validity)))
    //             .jwtID(UUID.randomUUID().toString())
    //             .claim("userId", user.getId().toString())
    //             .claim("token_type", tokenType)
    //             .claim("roles", roles)
    //             .build();

    //     try {
    //         JWSHeader jwsHeader = new JWSHeader.Builder(JWSAlgorithm.HS256)
    //             .type(JOSEObjectType.JWT)
    //             .build();
    //         SignedJWT signedJWT = new SignedJWT(jwsHeader, claims);
    //         JWSSigner signer = new MACSigner(secret.getBytes(StandardCharsets.UTF_8));
    //         signedJWT.sign(signer);
    //         return signedJWT.serialize();
    //     } catch (JOSEException e) {
    //         throw new RuntimeException("Failed to generate JWT", e);
    //     }
    // }

    // @Override
    // public RefreshToken generateAndPersistRefreshToken(User user) {
    //     String refreshToken = UUID.randomUUID().toString();

    //     RefreshToken refreshTokenEntity = new RefreshToken();
    //     refreshTokenEntity.setRefreshToken(refreshToken);
    //     refreshTokenEntity.setUser(user);
    //     refreshTokenEntity.setExpiresAt(Instant.now().plusMillis(refreshExpiration));
    //     refreshTokenEntity.setRevoked(false);

    //     refreshTokenRepository.save(refreshTokenEntity);
        
    //     return refreshTokenEntity;
    // }

    // private JWTClaimsSet extractVerifiedClaims(String token) {
    //     try {
    //         SignedJWT jwt = SignedJWT.parse(token);

    //         JWSVerifier verifier =
    //                 new MACVerifier(secret.getBytes(StandardCharsets.UTF_8));

    //         if (!jwt.verify(verifier)) {
    //             throw new BadCredentialsException("Invalid JWT signature");
    //         }

    //         return jwt.getJWTClaimsSet();

    //     } catch (Exception e) {
    //         throw new BadCredentialsException("Invalid JWT", e);
    //     }
    // }

    // @Override
    // public boolean isExpired(String token) {
    //     return extractVerifiedClaims(token)
    //             .getExpirationTime()
    //             .before(new Date());
    // }

    // @Override
    // public String extractUsername(String token) {
    //     return extractVerifiedClaims(token).getSubject();
    // }

    // @Override
    // public boolean isTokenValid(String token, UserDetails user) {
    //     String username = extractUsername(token);

    //     return username.equals(user.getUsername())
    //             && !isExpired(token);
    // }

    /**
     * 1. Generates short-lived User JWT for client-facing apps
     */
    @Override
    public String generateToken(CustomUserDetails user) {
        Instant now = Instant.now();
        List<String> roles = user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getUsername()) // Usually email or unique username
                .audience(List.of("client-facing-backend")) // Isolated audience target
                .issuedAt(now)
                .expiresAt(now.plusMillis(expiration))
                .id(UUID.randomUUID().toString())
                .claim("userId", user.getId().toString())
                .claim("token_type", "access")
                .claim("roles", roles)
                .build();

        return encodeJwt(claims);
    }

    /**
     * 2. Generates short-lived Machine-to-Machine (M2M) JWT for internal microservices
     * Note: Completely isolates system credentials from user identities.
     */
    @Override
    public String generateServiceToken(String serviceName, List<String> scopes) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(serviceName) // The calling client id e.g. "payment-service"
                .audience(List.of("internal-services")) // Enforces internal network constraint
                .issuedAt(now)
                .expiresAt(now.plus(1, ChronoUnit.HOURS)) // M2M tokens typically live slightly longer than user tokens
                .id(UUID.randomUUID().toString())
                .claim("token_type", "m2m")
                .claim("scp", scopes) // Standard OAuth2 naming convention for scopes
                .build();

        return encodeJwt(claims);
    }

    /**
     * Helper logic to build JWS headers and sign payloads using NimbusJwtEncoder
     */
    private String encodeJwt(JwtClaimsSet claims) {
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256)
                .header("kid", rsaKey.getKeyID()) // Attaches key ID so downstream engines resolve the correct key
                .type("JWT")
                .build();

        return this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /**
     * 3. Database-backed pseudorandom Refresh Token engine
     */
    @Override
    public RefreshToken generateAndPersistRefreshToken(User user) {
        String randomUuidToken = UUID.randomUUID().toString();

        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setRefreshToken(randomUuidToken);
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setExpiresAt(Instant.now().plusMillis(refreshExpiration));
        refreshTokenEntity.setRevoked(false);

        return refreshTokenRepository.save(refreshTokenEntity);
    }

    /**
     * Validates and structuralizes JWT entirely using cryptographic signatures via JwtDecoder
     */
    private Jwt decodeAndVerify(String token) {
        try {
            // Uses your public key to verify signature, issuer, and expiration bounds in-memory
            return jwtDecoder.decode(token);
        } catch (Exception e) {
            throw new BadCredentialsException("Invalid or expired JWT token signature", e);
        }
    }

    @Override
    public boolean isExpired(String token) {
        Instant expiresAt = decodeAndVerify(token).getExpiresAt();
        return expiresAt != null && expiresAt.isBefore(Instant.now());
    }

    @Override
    public String extractUsername(String token) {
        return decodeAndVerify(token).getSubject();
    }

    @Override
    public boolean isTokenValid(String token, UserDetails user) {
        String username = extractUsername(token);
        return username.equals(user.getUsername()) && !isExpired(token);
    }
}
