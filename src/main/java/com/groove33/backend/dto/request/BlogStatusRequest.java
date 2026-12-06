package com.groove33.backend.dto.request;

import com.groove33.backend.entity.BlogStatus;
import jakarta.validation.constraints.NotNull;

public record BlogStatusRequest(@NotNull BlogStatus status) {
}
