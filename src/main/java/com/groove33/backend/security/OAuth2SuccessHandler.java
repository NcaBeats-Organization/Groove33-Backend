package com.groove33.backend.security;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.service.AuthResult;
import com.groove33.backend.service.AuthService;
import com.groove33.backend.service.GoogleProfile;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;
    private final CookieService cookieService;
    private final AppProperties properties;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        try {
            OidcUser oidcUser = (OidcUser) authentication.getPrincipal();
            Map<String, Object> claims = oidcUser.getClaims();
            String email = claim(claims, "email");
            String subject = claim(claims, "sub");
            if (email == null || subject == null) {
                response.sendRedirect(properties.getFrontendUrl() + "/ingresar?error=oauth");
                return;
            }
            AuthResult result = authService.loginWithGoogle(new GoogleProfile(
                    subject,
                    email,
                    claim(claims, "name"),
                    claim(claims, "given_name"),
                    claim(claims, "family_name"),
                    claim(claims, "picture")
            ), request.getHeader("User-Agent"), clientIp(request));

            cookieService.addAuthCookies(response, result.accessToken(), result.refreshToken());
            String target = !result.user().profileCompleted()
                    ? "/completar-perfil"
                    : result.user().role().name().equals("ADMIN")
                    ? "/admin"
                    : result.user().role().name().equals("VENDEDOR")
                    ? "/vendedor"
                    : "/mi-cuenta";
            response.sendRedirect(UriComponentsBuilder.fromUriString(properties.getFrontendUrl())
                    .path(target)
                    .queryParam("oauth", "ok")
                    .build()
                    .toUriString());
        } catch (Exception ex) {
            response.sendRedirect(properties.getFrontendUrl() + "/ingresar?error=oauth");
        }
    }

    private String claim(Map<String, Object> claims, String key) {
        Object value = claims.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
