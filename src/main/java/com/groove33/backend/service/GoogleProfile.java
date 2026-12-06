package com.groove33.backend.service;

public record GoogleProfile(
        String subject,
        String email,
        String name,
        String firstName,
        String lastName,
        String picture
) {
}
