package com.groove33.backend.repository;

import com.groove33.backend.entity.AuthProvider;
import com.groove33.backend.entity.OAuthIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OAuthIdentityRepository extends JpaRepository<OAuthIdentity, Long> {
    Optional<OAuthIdentity> findByProviderAndProviderUserId(AuthProvider provider, String providerUserId);
    Optional<OAuthIdentity> findByUserIdAndProvider(Long userId, AuthProvider provider);

    @Modifying
    @Query("delete from OAuthIdentity o where o.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
