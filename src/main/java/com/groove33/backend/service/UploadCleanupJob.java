package com.groove33.backend.service;

import com.groove33.backend.upload.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.uploads", name = "cleanup-enabled", havingValue = "true", matchIfMissing = true)
public class UploadCleanupJob {

    private final UploadService uploadService;

    @Scheduled(fixedDelayString = "${app.uploads.cleanup-interval-ms:3600000}")
    public void run() {
        uploadService.cleanup();
    }
}
