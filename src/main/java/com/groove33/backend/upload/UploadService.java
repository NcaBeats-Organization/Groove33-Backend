package com.groove33.backend.upload;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.dto.response.CompletedUploadResponse;
import com.groove33.backend.dto.response.PresignUploadResponse;
import com.groove33.backend.entity.Role;
import com.groove33.backend.entity.UploadAsset;
import com.groove33.backend.entity.UploadAssetStatus;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.CategoryRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.UploadAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadService {

    private static final List<UploadAssetStatus> CLEANABLE = List.of(
            UploadAssetStatus.PENDING,
            UploadAssetStatus.COMPLETED,
            UploadAssetStatus.ORPHANED
    );

    private final R2UploadService r2UploadService;
    private final UploadAssetRepository uploadAssetRepository;
    private final ProductRepository productRepository;
    private final BlogPostRepository blogPostRepository;
    private final CategoryRepository categoryRepository;
    private final AppProperties properties;
    private final Clock clock;

    @Transactional
    public PresignUploadResponse presign(UploadScope scope, String contentType, long size, Role role, Long userId) {
        PresignUploadResponse response = r2UploadService.presign(scope, contentType, size, role);
        uploadAssetRepository.save(UploadAsset.builder()
                .objectKey(response.key())
                .publicUrl(response.publicUrl())
                .scope(scope)
                .uploadedBy(userId)
                .status(UploadAssetStatus.PENDING)
                .build());
        return response;
    }

    @Transactional
    public CompletedUploadResponse complete(UploadScope scope, String key, Role role, Long userId) {
        CompletedUploadResponse response = r2UploadService.complete(scope, key, role);
        UploadAsset asset = uploadAssetRepository.findByObjectKey(key).orElseGet(() -> UploadAsset.builder()
                .objectKey(key)
                .publicUrl(response.publicUrl())
                .scope(scope)
                .uploadedBy(userId)
                .status(UploadAssetStatus.PENDING)
                .build());
        asset.setPublicUrl(response.publicUrl());
        asset.setStatus(UploadAssetStatus.COMPLETED);
        uploadAssetRepository.save(asset);
        return response;
    }

    @Transactional
    public void markLinked(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) return;
        uploadAssetRepository.findByPublicUrl(publicUrl).ifPresent(asset -> {
            if (asset.getStatus() != UploadAssetStatus.LINKED) {
                asset.setStatus(UploadAssetStatus.LINKED);
                uploadAssetRepository.save(asset);
            }
        });
    }

    /**
     * Borra el archivo si ya no lo referencia ningún producto, blog ni categoría.
     * Si R2 falla, el asset queda ORPHANED para que el job lo reintente.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deleteIfUnreferenced(UploadScope scope, String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) return;
        if (isReferenced(publicUrl)) {
            markLinked(publicUrl);
            return;
        }

        UploadAsset asset = uploadAssetRepository.findByPublicUrl(publicUrl).orElse(null);
        if (asset != null) {
            try {
                r2UploadService.deleteKey(asset.getScope(), asset.getObjectKey());
                uploadAssetRepository.delete(asset);
            } catch (RuntimeException exception) {
                log.warn("No se pudo borrar el asset {}; queda para limpieza", asset.getObjectKey(), exception);
                asset.setStatus(UploadAssetStatus.ORPHANED);
                uploadAssetRepository.save(asset);
            }
            return;
        }

        String key = r2UploadService.extractManagedKey(scope, publicUrl);
        if (key == null) return;
        try {
            r2UploadService.deleteKey(scope, key);
        } catch (RuntimeException exception) {
            log.warn("No se pudo borrar el archivo huérfano {}; queda para limpieza", key, exception);
            uploadAssetRepository.save(UploadAsset.builder()
                    .objectKey(key)
                    .publicUrl(publicUrl)
                    .scope(scope)
                    .status(UploadAssetStatus.ORPHANED)
                    .build());
        }
    }

    public void cleanup() {
        Instant cutoff = Instant.now(clock).minus(properties.getUploads().getCleanupAfter());
        List<UploadAsset> stale = uploadAssetRepository
                .findTop100ByStatusInAndUpdatedAtBeforeOrderByUpdatedAtAsc(CLEANABLE, cutoff);
        for (UploadAsset asset : stale) {
            try {
                if (isReferenced(asset.getPublicUrl())) {
                    asset.setStatus(UploadAssetStatus.LINKED);
                    uploadAssetRepository.save(asset);
                    continue;
                }
                r2UploadService.deleteKey(asset.getScope(), asset.getObjectKey());
                uploadAssetRepository.delete(asset);
            } catch (RuntimeException exception) {
                log.warn("No se pudo limpiar el asset {}", asset.getObjectKey(), exception);
                asset.setStatus(UploadAssetStatus.ORPHANED);
                uploadAssetRepository.save(asset);
            }
        }
    }

    private boolean isReferenced(String publicUrl) {
        return productRepository.existsByImageUrl(publicUrl)
                || blogPostRepository.existsByImageUrl(publicUrl)
                || categoryRepository.existsByImageUrl(publicUrl);
    }
}
