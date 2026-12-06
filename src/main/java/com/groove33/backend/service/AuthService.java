package com.groove33.backend.service;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.dto.request.CompleteProfileRequest;
import com.groove33.backend.dto.request.LoginRequest;
import com.groove33.backend.dto.request.RegisterRequest;
import com.groove33.backend.dto.response.UserResponse;
import com.groove33.backend.entity.Address;
import com.groove33.backend.entity.AuthProvider;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.NewsletterSubscriber;
import com.groove33.backend.entity.OAuthIdentity;
import com.groove33.backend.entity.RefreshToken;
import com.groove33.backend.entity.Region;
import com.groove33.backend.entity.Role;
import com.groove33.backend.entity.User;
import com.groove33.backend.entity.UserProfile;
import com.groove33.backend.entity.Wallet;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.UserMapper;
import com.groove33.backend.repository.AddressRepository;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.NewsletterSubscriberRepository;
import com.groove33.backend.repository.OAuthIdentityRepository;
import com.groove33.backend.repository.RefreshTokenRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.UserProfileRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.repository.WalletRepository;
import com.groove33.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final OAuthIdentityRepository oauthIdentityRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
    private final AddressRepository addressRepository;
    private final WalletRepository walletRepository;
    private final NewsletterSubscriberRepository newsletterRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AppProperties properties;

    @Transactional
    public AuthResult register(RegisterRequest request, String userAgent, String ip) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("email_exists", "Ese correo ya está registrado.");
        }
        String run = normalizeRun(request.run());
        if (profileRepository.findByRun(run).isPresent()) {
            throw ApiException.conflict("run_exists", "Ese RUN ya está registrado.");
        }
        Region region = findRegion(request.regionId());
        Comuna comuna = findComuna(request.comunaId(), region.getId());

        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.CLIENTE)
                .active(true)
                .emailVerified(false)
                .profileCompleted(true)
                .build());

        UserProfile profile = profileRepository.save(UserProfile.builder()
                .user(user)
                .run(run)
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .phone(request.phone())
                .birthDate(request.birthDate())
                .newsletterOptIn(request.newsletterOptIn())
                .priceAlertsOptIn(request.priceAlertsOptIn())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build());

        createWallet(user, BigDecimal.ZERO);
        upsertDefaultAddress(user, region, comuna, request.address(), request.firstName(), request.phone());
        upsertNewsletter(user, request.newsletterOptIn());

        return issue(user, profile, userAgent, ip);
    }

    @Transactional
    public AuthResult login(LoginRequest request, String userAgent, String ip) {
        User user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .orElseThrow(() -> ApiException.unauthorized("Credenciales inválidas."));
        if (!user.isActive() || user.getDeletedAt() != null) {
            throw ApiException.unauthorized("Credenciales inválidas.");
        }
        if (user.getPasswordHash() == null) {
            throw ApiException.unauthorized("Esta cuenta usa Google. Ingresa con Google.");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Credenciales inválidas.");
        }
        return issue(user, profileRepository.findById(user.getId()).orElse(null), userAgent, ip);
    }

    @Transactional
    public AuthResult refresh(String refreshToken, String userAgent, String ip) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw ApiException.unauthorized("Sesión expirada.");
        }
        Jwt jwt;
        try {
            jwt = jwtService.decode(refreshToken);
        } catch (Exception ex) {
            throw ApiException.unauthorized("Sesión expirada.");
        }
        if (!"refresh".equals(jwt.getClaimAsString("type"))) {
            throw ApiException.unauthorized("Token inválido.");
        }
        UUID jti;
        try {
            jti = UUID.fromString(jwt.getId());
        } catch (Exception ex) {
            throw ApiException.unauthorized("Token inválido.");
        }
        User user = userRepository.findById(Long.valueOf(jwt.getSubject()))
                .orElseThrow(() -> ApiException.unauthorized("Sesión expirada."));
        if (!user.isActive() || user.getDeletedAt() != null) {
            throw ApiException.unauthorized("Sesión expirada.");
        }
        Number tokenVersion = jwt.getClaim("tokenVersion");
        if (tokenVersion == null || tokenVersion.intValue() != user.getTokenVersion()) {
            throw ApiException.unauthorized("Sesión expirada.");
        }
        RefreshToken stored = refreshTokenRepository.findByJti(jti)
                .orElseThrow(() -> ApiException.unauthorized("Sesión expirada."));
        if (stored.getRevokedAt() != null) {
            refreshTokenRepository.revokeAllByUserId(user.getId(), Instant.now());
            throw ApiException.unauthorized("Sesión revocada. Inicia sesión nuevamente.");
        }
        if (stored.getExpiresAt().isBefore(Instant.now()) || !stored.getTokenHash().equals(jwtService.hash(refreshToken))) {
            throw ApiException.unauthorized("Sesión expirada.");
        }

        String newAccess = jwtService.createAccessToken(user);
        UUID newJti = UUID.randomUUID();
        String newRefresh = jwtService.createRefreshToken(user, newJti);
        RefreshToken created = refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .jti(newJti)
                .tokenHash(jwtService.hash(newRefresh))
                .expiresAt(Instant.now().plusMillis(properties.getJwt().getRefreshTtlMs()))
                .userAgent(userAgent)
                .ip(ip)
                .build());
        stored.setRevokedAt(Instant.now());
        stored.setReplacedById(created.getId());
        refreshTokenRepository.save(stored);

        UserProfile profile = profileRepository.findById(user.getId()).orElse(null);
        return new AuthResult(toResponse(user, profile), newAccess, newRefresh);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) return;
        try {
            Jwt jwt = jwtService.decode(refreshToken);
            refreshTokenRepository.findByJti(UUID.fromString(jwt.getId())).ifPresent(token -> {
                if (token.getRevokedAt() == null) {
                    token.setRevokedAt(Instant.now());
                    refreshTokenRepository.save(token);
                }
            });
        } catch (Exception ignored) {
            // Logout is idempotent.
        }
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .filter(u -> u.isActive() && u.getDeletedAt() == null)
                .orElseThrow(() -> ApiException.unauthorized("Sesión expirada."));
        return toResponse(user, profileRepository.findById(userId).orElse(null));
    }

    @Transactional
    public UserResponse completeProfile(Long userId, CompleteProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        String run = normalizeRun(request.run());
        profileRepository.findByRun(run).ifPresent(existing -> {
            if (!existing.getUserId().equals(userId)) {
                throw ApiException.conflict("run_exists", "Ese RUN ya está registrado.");
            }
        });
        Region region = findRegion(request.regionId());
        Comuna comuna = findComuna(request.comunaId(), region.getId());
        UserProfile profile = profileRepository.findById(userId).orElseGet(() -> UserProfile.builder()
                .user(user)
                .createdAt(Instant.now())
                .build());
        profile.setRun(run);
        profile.setFirstName(request.firstName().trim());
        profile.setLastName(request.lastName().trim());
        profile.setPhone(request.phone());
        profile.setBirthDate(request.birthDate());
        profile.setNewsletterOptIn(request.newsletterOptIn());
        profile.setPriceAlertsOptIn(request.priceAlertsOptIn());
        profile.setUpdatedAt(Instant.now());
        profileRepository.save(profile);
        upsertDefaultAddress(user, region, comuna, request.address(), request.firstName(), request.phone());
        upsertNewsletter(user, request.newsletterOptIn());
        user.setProfileCompleted(true);
        userRepository.save(user);
        return toResponse(user, profile);
    }

    @Transactional
    public void deleteAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        user.setActive(false);
        user.setDeletedAt(Instant.now());
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(userId, Instant.now());
    }

    @Transactional
    public AuthResult loginWithGoogle(GoogleProfile google, String userAgent, String ip) {
        OAuthIdentity identity = oauthIdentityRepository
                .findByProviderAndProviderUserId(AuthProvider.GOOGLE, google.subject())
                .orElse(null);
        User user;
        boolean newUser = false;

        if (identity != null) {
            user = identity.getUser();
        } else {
            user = userRepository.findByEmailIgnoreCase(normalizeEmail(google.email())).orElse(null);
            if (user == null) {
                newUser = true;
                user = userRepository.save(User.builder()
                        .email(normalizeEmail(google.email()))
                        .role(Role.CLIENTE)
                        .active(true)
                        .emailVerified(true)
                        .profileCompleted(false)
                        .build());
                createWallet(user, BigDecimal.ZERO);
            }
            oauthIdentityRepository.save(OAuthIdentity.builder()
                    .user(user)
                    .provider(AuthProvider.GOOGLE)
                    .providerUserId(google.subject())
                    .emailAtProvider(google.email())
                    .linkedAt(Instant.now())
                    .build());
        }

        if (!user.isActive() || user.getDeletedAt() != null) {
            throw ApiException.forbidden("Esta cuenta está deshabilitada.");
        }
        user.setEmailVerified(true);
        userRepository.save(user);

        UserProfile profile = profileRepository.findById(user.getId()).orElse(null);
        if (profile == null) {
            profile = profileRepository.save(UserProfile.builder()
                    .user(user)
                    .newsletterOptIn(true)
                    .priceAlertsOptIn(false)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build());
        }
        if (profile.getFirstName() == null && google.firstName() != null) {
            profile.setFirstName(google.firstName());
        }
        if (profile.getLastName() == null && google.lastName() != null) {
            profile.setLastName(google.lastName());
        }
        if (profile.getAvatarUrl() == null && google.picture() != null) {
            profile.setAvatarUrl(google.picture());
        }
        profile.setUpdatedAt(Instant.now());
        profileRepository.save(profile);

        if (newUser) {
            upsertNewsletter(user, true);
        }

        return issue(user, profile, userAgent, ip);
    }

    private AuthResult issue(User user, UserProfile profile, String userAgent, String ip) {
        String access = jwtService.createAccessToken(user);
        UUID jti = UUID.randomUUID();
        String refresh = jwtService.createRefreshToken(user, jti);
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .jti(jti)
                .tokenHash(jwtService.hash(refresh))
                .expiresAt(Instant.now().plusMillis(properties.getJwt().getRefreshTtlMs()))
                .userAgent(userAgent)
                .ip(ip)
                .build());
        return new AuthResult(toResponse(user, profile), access, refresh);
    }

    private UserResponse toResponse(User user, UserProfile profile) {
        Wallet wallet = walletRepository.findById(user.getId()).orElse(null);
        String provider = oauthIdentityRepository
                .findByUserIdAndProvider(user.getId(), AuthProvider.GOOGLE)
                .isPresent() ? "GOOGLE" : "LOCAL";
        return userMapper.toResponse(user, profile, wallet, provider);
    }

    private void createWallet(User user, BigDecimal initialBalance) {
        walletRepository.save(Wallet.builder()
                .user(user)
                .balance(initialBalance)
                .updatedAt(Instant.now())
                .build());
    }

    private void upsertDefaultAddress(User user, Region region, Comuna comuna, String street,
                                      String recipient, String phone) {
        Address address = addressRepository.findByUserIdAndIsDefaultTrue(user.getId())
                .orElseGet(() -> Address.builder()
                        .user(user)
                        .label("Principal")
                        .build());
        address.setRegion(region);
        address.setComuna(comuna);
        address.setStreet(street.trim());
        address.setRecipient(recipient);
        address.setPhone(phone);
        address.setDefault(true);
        addressRepository.save(address);
    }

    private void upsertNewsletter(User user, boolean subscribed) {
        NewsletterSubscriber subscriber = newsletterRepository.findByEmailIgnoreCase(user.getEmail())
                .orElseGet(() -> NewsletterSubscriber.builder()
                        .email(user.getEmail())
                        .user(user)
                        .build());
        subscriber.setUser(user);
        subscriber.setActive(subscribed);
        subscriber.setUnsubscribedAt(subscribed ? null : Instant.now());
        newsletterRepository.save(subscriber);
    }

    private Region findRegion(Long id) {
        return regionRepository.findById(id)
                .orElseThrow(() -> ApiException.badRequest("invalid_region", "Región inválida."));
    }

    private Comuna findComuna(Long id, Long regionId) {
        Comuna comuna = comunaRepository.findById(id)
                .orElseThrow(() -> ApiException.badRequest("invalid_comuna", "Comuna inválida."));
        if (!comuna.getRegion().getId().equals(regionId)) {
            throw ApiException.badRequest("invalid_comuna", "La comuna no pertenece a la región.");
        }
        return comuna;
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeRun(String run) {
        return run == null ? null : run.replace(".", "").replace("-", "").trim().toUpperCase(Locale.ROOT);
    }
}
