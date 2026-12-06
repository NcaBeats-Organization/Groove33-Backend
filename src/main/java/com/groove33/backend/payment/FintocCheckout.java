package com.groove33.backend.payment;

public record FintocCheckout(String sessionId, String redirectUrl, String rawResponse) {
}
