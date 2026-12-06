package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.AdminUserRequest;
import com.groove33.backend.dto.response.AdminUserResponse;
import com.groove33.backend.entity.Address;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.NewsletterSubscriber;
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
import com.groove33.backend.repository.RefreshTokenRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.UserProfileRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final AddressRepository addressRepository;
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
    private final WalletRepository walletRepository;
    private final NewsletterSubscriberRepository newsletterRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> list(String q, int page, int size) {
        Page<User> result = q == null || q.isBlank()
                ? userRepository.findAll(PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)))
                : userRepository.findByEmailContainingIgnoreCase(q.trim(),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)));
        return PageResponse.from(result, this::map);
    }

    @Transactional
    public AdminUserResponse create(AdminUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("email_exists", "Ese correo ya está registrado.");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw ApiException.badRequest("password_required", "La contraseña es requerida.");
        }
        String run = normalizeRun(request.run());
        if (profileRepository.findByRun(run).isPresent()) {
            throw ApiException.conflict("run_exists", "Ese RUN ya está registrado.");
        }
        Region region = region(request.regionId());
        Comuna comuna = comuna(request.comunaId(), region.getId());
        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role())
                .active(request.active())
                .emailVerified(true)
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
        if (request.role() == Role.CLIENTE) {
            walletRepository.save(Wallet.builder()
                    .user(user)
                    .balance(BigDecimal.ZERO)
                    .updatedAt(Instant.now())
                    .build());
        }
        Address address = addressRepository.save(Address.builder()
                .user(user)
                .label("Principal")
                .recipient(request.firstName() + " " + request.lastName())
                .phone(request.phone())
                .street(request.address().trim())
                .region(region)
                .comuna(comuna)
                .isDefault(true)
                .build());
        upsertNewsletter(user, request.newsletterOptIn());
        return userMapper.toAdminResponse(user, profile, address);
    }

    @Transactional
    public AdminUserResponse update(Long id, AdminUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw ApiException.conflict("email_exists", "Ese correo ya está registrado.");
        });
        String run = normalizeRun(request.run());
        profileRepository.findByRun(run).ifPresent(existing -> {
            if (!existing.getUserId().equals(id)) throw ApiException.conflict("run_exists", "Ese RUN ya está registrado.");
        });
        Region region = region(request.regionId());
        Comuna comuna = comuna(request.comunaId(), region.getId());
        boolean roleChanged = user.getRole() != request.role();
        boolean activeChanged = user.isActive() != request.active();
        user.setEmail(email);
        user.setRole(request.role());
        user.setActive(request.active());
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        if (roleChanged || activeChanged) {
            user.setTokenVersion(user.getTokenVersion() + 1);
            refreshTokenRepository.revokeAllByUserId(user.getId(), Instant.now());
        }
        userRepository.save(user);
        UserProfile profile = profileRepository.findById(id).orElseGet(() -> UserProfile.builder()
                .user(user).userId(id).createdAt(Instant.now()).build());
        profile.setRun(run);
        profile.setFirstName(request.firstName().trim());
        profile.setLastName(request.lastName().trim());
        profile.setPhone(request.phone());
        profile.setBirthDate(request.birthDate());
        profile.setNewsletterOptIn(request.newsletterOptIn());
        profile.setPriceAlertsOptIn(request.priceAlertsOptIn());
        profile.setUpdatedAt(Instant.now());
        profileRepository.save(profile);
        Address address = addressRepository.findByUserIdAndIsDefaultTrue(id).orElseGet(() -> Address.builder()
                .user(user).label("Principal").isDefault(true).build());
        address.setRegion(region);
        address.setComuna(comuna);
        address.setStreet(request.address().trim());
        address.setRecipient(request.firstName() + " " + request.lastName());
        address.setPhone(request.phone());
        addressRepository.save(address);
        if (request.role() == Role.CLIENTE && walletRepository.findById(id).isEmpty()) {
            walletRepository.save(Wallet.builder().user(user).userId(id)
                    .balance(BigDecimal.ZERO).updatedAt(Instant.now()).build());
        }
        upsertNewsletter(user, request.newsletterOptIn());
        return userMapper.toAdminResponse(user, profile, address);
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        user.setActive(false);
        user.setDeletedAt(Instant.now());
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(id, Instant.now());
    }

    private AdminUserResponse map(User user) {
        return userMapper.toAdminResponse(user,
                profileRepository.findById(user.getId()).orElse(null),
                addressRepository.findByUserIdAndIsDefaultTrue(user.getId()).orElse(null));
    }

    private Region region(Long id) {
        return regionRepository.findById(id)
                .orElseThrow(() -> ApiException.badRequest("invalid_region", "Región inválida."));
    }

    private Comuna comuna(Long id, Long regionId) {
        Comuna comuna = comunaRepository.findById(id)
                .orElseThrow(() -> ApiException.badRequest("invalid_comuna", "Comuna inválida."));
        if (!comuna.getRegion().getId().equals(regionId)) {
            throw ApiException.badRequest("invalid_comuna", "La comuna no pertenece a la región.");
        }
        return comuna;
    }

    private void upsertNewsletter(User user, boolean subscribed) {
        NewsletterSubscriber subscriber = newsletterRepository.findByEmailIgnoreCase(user.getEmail())
                .orElseGet(() -> NewsletterSubscriber.builder().email(user.getEmail()).user(user).build());
        subscriber.setUser(user);
        subscriber.setActive(subscribed);
        subscriber.setUnsubscribedAt(subscribed ? null : Instant.now());
        newsletterRepository.save(subscriber);
    }

    private String normalizeRun(String run) {
        return run == null ? null : run.replace(".", "").replace("-", "").trim().toUpperCase(Locale.ROOT);
    }
}
