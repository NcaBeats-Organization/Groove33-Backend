package com.groove33.backend.dto.response;

public record TrackResponse(
        String side,
        int position,
        String title,
        String duration
) {
}
