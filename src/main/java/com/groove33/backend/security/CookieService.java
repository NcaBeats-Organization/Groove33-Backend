package com.groove33.backend.security;

import com.groove33.backend.config.AppProperties;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class CookieService {

    public static final String ACCESS_COOKIE = "g33_access";
    public static final String REFRESH_COOKIE = "g33_refresh";

    private final AppProperties properties;

    public void addAuthCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie(accessToken).build().toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie(refreshToken).build().toString());
    }

    public void clearAuthCookies(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie("").maxAge(Duration.ZERO).build().toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("").maxAge(Duration.ZERO).build().toString());
    }

    private ResponseCookie.ResponseCookieBuilder accessCookie(String value) {
        return baseCookie(ACCESS_COOKIE, value, properties.getJwt().getAccessTtlMs(), "/");
    }

    private ResponseCookie.ResponseCookieBuilder refreshCookie(String value) {
        return baseCookie(REFRESH_COOKIE, value, properties.getJwt().getRefreshTtlMs(), "/api/v1/auth");
    }

    private ResponseCookie.ResponseCookieBuilder baseCookie(String name, String value, long ttlMs, String path) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(properties.getCookie().isSecure())
                .sameSite(name.equals(REFRESH_COOKIE) ? "Strict" : "Lax")
                .path(path)
                .maxAge(Duration.ofMillis(ttlMs));
        if (properties.getCookie().getDomain() != null && !properties.getCookie().getDomain().isBlank()) {
            builder.domain(properties.getCookie().getDomain());
        }
        return builder;
    }
}
