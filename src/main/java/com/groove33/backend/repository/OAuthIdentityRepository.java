package com.groove33.backend.repository;

import com.groove33.backend.entity.AuthProvider;
import com.groove33.backend.entity.OAuthIdentity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OAuthIdentityRepository extends JpaRepository<OAuthIdentity, Long> {
    Optional<OAuthIdentity> findByProviderAndProviderUserId(AuthProvider provider, String providerUserId);
    Optional<OAuthIdentity> findByUserIdAndProvider(Long userId, AuthProvider provider);
}
