package com.sum.spring_security_oidc_m2m.oidc;

import java.util.Optional;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import com.sum.spring_security_oidc_m2m.entity.AuthProvider;
import com.sum.spring_security_oidc_m2m.entity.User;
import com.sum.spring_security_oidc_m2m.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {

        OidcUser oidcUser = super.loadUser(userRequest);

        String sub = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();
        String picture = oidcUser.getPicture();

        // If OIDC User already exists in the database 
        Optional<User> providerUser =
                userRepository.findByProviderAndProviderUserId(
                        AuthProvider.GOOGLE,
                        sub);

        if (providerUser.isPresent()) 
            return oidcUser;

        // If OIDC User doesn't exist but a user with the same email is created previously
        // using email + password 
        Optional<User> emailUser = 
                userRepository.findByEmail(email);

        if (emailUser.isPresent()) {

            User user = emailUser.get();

            if (user.getProvider() != AuthProvider.GOOGLE) {
                user.setProvider(AuthProvider.GOOGLE);
                user.setProviderUserId(sub);
                user.setName(name);
                user.setPicture(picture);

                userRepository.save(user);

            } else {
                throw new OAuth2AuthenticationException("Google account mismatch");
            }
        } else {
            
            User user = new User();

            user.setEmail(email);
            user.setEnabled(true);
            user.setProvider(AuthProvider.GOOGLE);
            user.setProviderUserId(sub);
            user.setName(name);
            user.setPicture(picture);

            userRepository.save(user);
        }

        return oidcUser;
    }
}
