package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.dto.request.CompleteProfileRequest;
import com.groove33.backend.dto.request.LoginRequest;
import com.groove33.backend.dto.request.RegisterRequest;
import com.groove33.backend.dto.request.UpdateCredentialsRequest;
import com.groove33.backend.dto.response.AuthResponse;
import com.groove33.backend.dto.response.SessionResponse;
import com.groove33.backend.dto.response.UserResponse;
import com.groove33.backend.security.CookieService;
import com.groove33.backend.service.AuthResult;
import com.groove33.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación")
public class AuthController {

    private final AuthService authService;
    private final CookieService cookieService;

    @PostMapping("/register")
    @Operation(summary = "Registrar cliente con email y contraseña")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request,
                                                 HttpServletRequest httpRequest,
                                                 HttpServletResponse response) {
        AuthResult result = authService.register(request, httpRequest.getHeader("User-Agent"), clientIp(httpRequest));
        cookieService.addAuthCookies(response, result.accessToken(), result.refreshToken());
        return ResponseEntity.ok(new AuthResponse(result.user()));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con email y contraseña")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request,
                                              HttpServletRequest httpRequest,
                                              HttpServletResponse response) {
        AuthResult result = authService.login(request, httpRequest.getHeader("User-Agent"), clientIp(httpRequest));
        cookieService.addAuthCookies(response, result.accessToken(), result.refreshToken());
        return ResponseEntity.ok(new AuthResponse(result.user()));
    }

    @PutMapping("/credentials")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar email y contraseña del administrador")
    public ResponseEntity<UserResponse> updateCredentials(@Valid @RequestBody UpdateCredentialsRequest request,
                                                          Authentication authentication) {
        return ResponseEntity.ok(authService.updateCredentials(CurrentUser.id(authentication), request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotar access y refresh token")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest request, HttpServletResponse response) {
        AuthResult result = authService.refresh(readCookie(request, CookieService.REFRESH_COOKIE),
                request.getHeader("User-Agent"), clientIp(request));
        cookieService.addAuthCookies(response, result.accessToken(), result.refreshToken());
        return ResponseEntity.ok(new AuthResponse(result.user()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión y revocar refresh token")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        authService.logout(readCookie(request, CookieService.REFRESH_COOKIE));
        cookieService.clearAuthCookies(response);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/session")
    @Operation(summary = "Estado de la sesión actual")
    public ResponseEntity<SessionResponse> session(Authentication authentication,
                                                   HttpServletRequest request) {
        Long userId = CurrentUser.idOrNull(authentication);
        if (userId == null) {
            boolean canRefresh = readCookie(request, CookieService.REFRESH_COOKIE) != null;
            return ResponseEntity.ok(new SessionResponse(false, canRefresh, null));
        }
        return ResponseEntity.ok(new SessionResponse(true, false, authService.me(userId)));
    }

    @GetMapping("/me")
    @Operation(summary = "Usuario autenticado")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authService.me(CurrentUser.id(authentication)));
    }

    @DeleteMapping("/account")
    @Operation(summary = "Eliminar mi cuenta")
    public ResponseEntity<Void> deleteAccount(Authentication authentication, HttpServletResponse response) {
        authService.deleteAccount(CurrentUser.id(authentication));
        cookieService.clearAuthCookies(response);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/profile")
    @Operation(summary = "Completar o actualizar perfil")
    public ResponseEntity<UserResponse> completeProfile(@Valid @RequestBody CompleteProfileRequest request,
                                                        Authentication authentication) {
        return ResponseEntity.ok(authService.completeProfile(CurrentUser.id(authentication), request));
    }

    private String readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if (name.equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
