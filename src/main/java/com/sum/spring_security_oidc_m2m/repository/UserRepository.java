package com.sum.spring_security_oidc_m2m.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sum.spring_security_oidc_m2m.entity.AuthProvider;
import com.sum.spring_security_oidc_m2m.entity.User;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<User> findByProviderAndProviderUserId(AuthProvider provider, String providerUserId);
}
