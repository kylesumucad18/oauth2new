package com.example.auth2.repository;

import com.example.auth2.model.AuthProvider;
import com.example.auth2.model.AuthProvider.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuthProviderRepository extends JpaRepository<AuthProvider, Long> {
    Optional<AuthProvider> findByProviderAndProviderUserId(Provider provider, String providerUserId);
}
