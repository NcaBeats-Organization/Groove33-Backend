package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.AdminClientRequest;
import com.groove33.backend.dto.request.AdminVendorRequest;
import com.groove33.backend.dto.response.AdminUserResponse;
import com.groove33.backend.entity.Address;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.Region;
import com.groove33.backend.entity.Role;
import com.groove33.backend.entity.User;
import com.groove33.backend.entity.UserProfile;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.UserMapper;
import com.groove33.backend.repository.AddressRepository;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.RefreshTokenRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.UserProfileRepository;
import com.groove33.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final AddressRepository addressRepository;
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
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
    public AdminUserResponse createClient(AdminClientRequest request) {
        return create(
                request.email(),
                request.password(),
                Role.CLIENTE,
                request.run(),
                request.firstName(),
                request.lastName(),
                request.phone(),
                request.birthDate(),
                null,
                request.regionId(),
                request.comunaId(),
                request.address(),
                request.active());
    }

    @Transactional
    public AdminUserResponse updateClient(Long id, AdminClientRequest request) {
        return update(
                id,
                Role.CLIENTE,
                request.email(),
                request.password(),
                request.run(),
                request.firstName(),
                request.lastName(),
                request.phone(),
                request.birthDate(),
                null,
                request.regionId(),
                request.comunaId(),
                request.address(),
                request.active());
    }

    @Transactional
    public AdminUserResponse createVendor(AdminVendorRequest request) {
        return create(
                request.email(),
                request.password(),
                Role.VENDEDOR,
                request.run(),
                request.firstName(),
                request.lastName(),
                request.phone(),
                null,
                request.companyName(),
                request.regionId(),
                request.comunaId(),
                request.address(),
                request.active());
    }

    @Transactional
    public AdminUserResponse updateVendor(Long id, AdminVendorRequest request) {
        return update(
                id,
                Role.VENDEDOR,
                request.email(),
                request.password(),
                request.run(),
                request.firstName(),
                request.lastName(),
                request.phone(),
                null,
                request.companyName(),
                request.regionId(),
                request.comunaId(),
                request.address(),
                request.active());
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        if (user.getRole() == Role.ADMIN) {
            throw ApiException.badRequest("admin_protected", "Los administradores se gestionan desde la base de datos.");
        }
        user.setDeletedAt(Instant.now());
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(id, Instant.now());
    }

    private AdminUserResponse create(
            String email,
            String password,
            Role role,
            String run,
            String firstName,
            String lastName,
            String phone,
            LocalDate birthDate,
            String companyName,
            Long regionId,
            Long comunaId,
            String address,
            boolean active) {
        String normalizedEmail = normalizeEmail(email);
        ensureEmailAvailable(normalizedEmail, null);
        if (password == null || password.isBlank()) {
            throw ApiException.badRequest("password_required", "La contraseña es requerida.");
        }
        String normalizedRun = normalizeRun(run);
        ensureRunAvailable(normalizedRun, null);

        Region region = regionId == null ? null : region(regionId);
        Comuna comuna = region == null || comunaId == null ? null : comuna(comunaId, region.getId());

        User user = userRepository.save(User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .deletedAt(active ? null : Instant.now())
                .emailVerified(true)
                .profileCompleted(true)
                .build());

        UserProfile profile = profileRepository.save(UserProfile.builder()
                .user(user)
                .run(normalizedRun)
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .phone(phone)
                .birthDate(birthDate)
                .companyName(companyName)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build());

        String recipient = (firstName.trim() + " " + lastName.trim()).trim();
        Address savedAddress = saveAddress(user, comuna, address, recipient, phone);
        return userMapper.toAdminResponse(user, profile, savedAddress);
    }

    private AdminUserResponse update(
            Long id,
            Role expectedRole,
            String email,
            String password,
            String run,
            String firstName,
            String lastName,
            String phone,
            LocalDate birthDate,
            String companyName,
            Long regionId,
            Long comunaId,
            String address,
            boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        if (user.getRole() != expectedRole) {
            throw ApiException.badRequest(
                    "role_mismatch",
                    expectedRole == Role.CLIENTE ? "Este usuario no es cliente." : "Este usuario no es vendedor.");
        }

        String normalizedEmail = normalizeEmail(email);
        ensureEmailAvailable(normalizedEmail, id);
        String normalizedRun = normalizeRun(run);
        ensureRunAvailable(normalizedRun, id);

        boolean activeChanged = user.isActive() != active;
        user.setEmail(normalizedEmail);
        if (activeChanged) {
            user.setDeletedAt(active ? null : Instant.now());
        }
        if (password != null && !password.isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(password));
        }
        if (activeChanged) {
            user.setTokenVersion(user.getTokenVersion() + 1);
            refreshTokenRepository.revokeAllByUserId(user.getId(), Instant.now());
        }
        userRepository.save(user);

        UserProfile profile = profileRepository.findById(id).orElseGet(() -> UserProfile.builder()
                .user(user).userId(id).createdAt(Instant.now()).build());
        profile.setRun(normalizedRun);
        profile.setFirstName(firstName.trim());
        profile.setLastName(lastName.trim());
        if (phone != null) {
            profile.setPhone(phone);
        }
        if (expectedRole == Role.VENDEDOR) {
            profile.setBirthDate(null);
            profile.setCompanyName(companyName);
        } else if (birthDate != null) {
            profile.setBirthDate(birthDate);
        }
        profile.setUpdatedAt(Instant.now());
        profileRepository.save(profile);

        Address savedAddress = addressRepository.findByUserIdAndIsDefaultTrue(id).orElse(null);
        if (regionId != null && comunaId != null && address != null && !address.isBlank()) {
            Region region = region(regionId);
            Comuna comuna = comuna(comunaId, region.getId());
            if (savedAddress == null) {
                savedAddress = Address.builder().user(user).label("Principal").isDefault(true).build();
            }
            savedAddress.setComuna(comuna);
            savedAddress.setStreet(address.trim());
            savedAddress.setRecipient((firstName.trim() + " " + lastName.trim()).trim());
            savedAddress.setPhone(phone);
            addressRepository.save(savedAddress);
        }
        return userMapper.toAdminResponse(user, profile, savedAddress);
    }

    private Address saveAddress(User user, Comuna comuna, String street, String recipient, String phone) {
        if (comuna == null || street == null || street.isBlank()) {
            return null;
        }
        return addressRepository.save(Address.builder()
                .user(user)
                .label("Principal")
                .recipient(recipient)
                .phone(phone)
                .street(street.trim())
                .comuna(comuna)
                .isDefault(true)
                .build());
    }

    private void ensureEmailAvailable(String email, Long currentUserId) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentUserId == null || !existing.getId().equals(currentUserId)) {
                throw ApiException.conflict("email_exists", "Ese correo ya está registrado.");
            }
        });
    }

    private void ensureRunAvailable(String run, Long currentUserId) {
        profileRepository.findByRun(run).ifPresent(existing -> {
            if (currentUserId == null || !existing.getUserId().equals(currentUserId)) {
                throw ApiException.conflict("run_exists", "Ese RUN ya está registrado.");
            }
        });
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

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeRun(String run) {
        return run == null ? null : run.replace(".", "").replace("-", "").trim().toUpperCase(Locale.ROOT);
    }
}
