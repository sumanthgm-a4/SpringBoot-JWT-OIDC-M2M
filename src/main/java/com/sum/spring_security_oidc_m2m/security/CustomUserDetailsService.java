package com.sum.spring_security_oidc_m2m.security;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.sum.spring_security_oidc_m2m.entity.User;
import com.sum.spring_security_oidc_m2m.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepository.findByEmail(username);

        User user = userOptional.orElseThrow(() -> 
            new UsernameNotFoundException("Username " + username + " not found"));

        return new CustomUserDetails(user);
    }
}
