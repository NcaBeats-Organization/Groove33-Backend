package com.groove33.backend.common;

import com.groove33.backend.entity.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long idOrNull(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return null;
        }
        return Long.valueOf(jwt.getSubject());
    }

    public static Long id(Authentication authentication) {
        Long id = idOrNull(authentication);
        if (id == null) {
            throw com.groove33.backend.exception.ApiException.unauthorized("Debes iniciar sesión.");
        }
        return id;
    }

    public static String email(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return null;
        }
        return jwt.getClaimAsString("email");
    }

    public static Role role(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return null;
        }
        return Role.valueOf(jwt.getClaimAsString("role"));
    }
}
