package com.groove33.backend.service;

import com.groove33.backend.dto.response.UserResponse;

public record AuthResult(UserResponse user, String accessToken, String refreshToken) {
}
