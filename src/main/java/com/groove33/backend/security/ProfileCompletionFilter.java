package com.groove33.backend.security;

import com.groove33.backend.entity.Role;
import com.groove33.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProfileCompletionFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof Jwt jwt
                && Role.CLIENTE.name().equals(jwt.getClaimAsString("role"))
                && !isAllowed(request.getRequestURI())) {
            Long userId = Long.valueOf(jwt.getSubject());
            boolean completed = userRepository.findById(userId)
                    .map(user -> user.isProfileCompleted())
                    .orElse(true);
            if (!completed) {
                response.setStatus(403);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getWriter(), Map.of(
                        "status", 403,
                        "error", "complete_profile_required",
                        "message", "Completa tu perfil para continuar."
                ));
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isAllowed(String path) {
        return path.equals("/api/v1/auth/me")
                || path.equals("/api/v1/auth/profile")
                || path.equals("/api/v1/auth/logout")
                || path.equals("/api/v1/auth/refresh")
                || path.equals("/api/v1/auth/session")
                || path.equals("/api/v1/contact")
                || path.startsWith("/api/v1/products")
                || path.startsWith("/api/v1/categories")
                || path.startsWith("/api/v1/blogs")
                || path.startsWith("/api/v1/regions")
                || path.startsWith("/api/v1/comunas")
                || path.startsWith("/api/v1/shipping");
    }
}
