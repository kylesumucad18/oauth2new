package com.example.auth2.service;

import com.example.auth2.model.AuthProvider;
import com.example.auth2.model.User;
import com.example.auth2.repository.AuthProviderRepository;
import com.example.auth2.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;
    private final AuthProviderRepository authProviderRepository;

    public CustomOAuth2UserService(UserRepository userRepository, AuthProviderRepository authProviderRepository) {
        this.userRepository = userRepository;
        this.authProviderRepository = authProviderRepository;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        if ("google".equals(registrationId)) {
            String googleId = (String) attributes.get("sub");
            String email = (String) attributes.get("email");
            String name = (String) attributes.get("name");
            String picture = (String) attributes.get("picture");

            Optional<AuthProvider> authProviderOpt = authProviderRepository.findByProviderAndProviderUserId(AuthProvider.Provider.GOOGLE, googleId);
            User user;
            if (authProviderOpt.isEmpty()) {
                user = new User();
                user.setEmail(email);
                user.setDisplayName(name);
                user.setAvatarUrl(picture);
                user = userRepository.save(user);
                AuthProvider authProvider = new AuthProvider();
                authProvider.setProvider(AuthProvider.Provider.GOOGLE);
                authProvider.setProviderUserId(googleId);
                authProvider.setProviderEmail(email);
                authProvider.setUser(user);
                authProviderRepository.save(authProvider);
            } else {
                user = authProviderOpt.get().getUser();
            }
            // Use DelegatingOAuth2User to add userId to authorities, etc.
            return new org.springframework.security.oauth2.core.user.DefaultOAuth2User(
                    oAuth2User.getAuthorities(),
                    attributes,
                    "sub");
        }
        // For other providers, fallback
        return oAuth2User;
    }
}
