package com.groove33.backend;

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
import com.groove33.backend.upload.R2UploadService;
import com.groove33.backend.upload.UploadScope;
import com.groove33.backend.upload.UploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UploadServiceTest {

    private static final String URL = "https://cdn.example.com/products/covers/11111111-1111-1111-1111-111111111111.webp";
    private static final String KEY = "products/covers/11111111-1111-1111-1111-111111111111.webp";

    @Mock
    private R2UploadService r2UploadService;
    @Mock
    private UploadAssetRepository uploadAssetRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private BlogPostRepository blogPostRepository;
    @Mock
    private CategoryRepository categoryRepository;

    private UploadService service;

    @BeforeEach
    void setUp() {
        AppProperties properties = new AppProperties();
        properties.getUploads().setCleanupAfter(java.time.Duration.ofHours(24));
        service = new UploadService(
                r2UploadService,
                uploadAssetRepository,
                productRepository,
                blogPostRepository,
                categoryRepository,
                properties,
                Clock.fixed(Instant.parse("2026-01-02T00:00:00Z"), ZoneOffset.UTC)
        );
    }

    @Test
    void presignStoresPendingAsset() {
        when(r2UploadService.presign(UploadScope.PRODUCT_COVER, "image/webp", 1000, Role.ADMIN))
                .thenReturn(new PresignUploadResponse("https://upload", KEY, URL, Instant.now(), Map.of()));

        service.presign(UploadScope.PRODUCT_COVER, "image/webp", 1000, Role.ADMIN, 7L);

        verify(uploadAssetRepository).save(any(UploadAsset.class));
    }

    @Test
    void completeMarksAssetCompleted() {
        when(r2UploadService.complete(UploadScope.PRODUCT_COVER, KEY, Role.ADMIN))
                .thenReturn(new CompletedUploadResponse(KEY, URL));
        UploadAsset asset = UploadAsset.builder()
                .objectKey(KEY)
                .publicUrl(URL)
                .scope(UploadScope.PRODUCT_COVER)
                .status(UploadAssetStatus.PENDING)
                .build();
        when(uploadAssetRepository.findByObjectKey(KEY)).thenReturn(Optional.of(asset));

        service.complete(UploadScope.PRODUCT_COVER, KEY, Role.ADMIN, 7L);

        assertThat(asset.getStatus()).isEqualTo(UploadAssetStatus.COMPLETED);
        verify(uploadAssetRepository).save(asset);
    }

    @Test
    void marksAssetLinked() {
        UploadAsset asset = asset(UploadAssetStatus.COMPLETED);
        when(uploadAssetRepository.findByPublicUrl(URL)).thenReturn(Optional.of(asset));

        service.markLinked(URL);

        assertThat(asset.getStatus()).isEqualTo(UploadAssetStatus.LINKED);
        verify(uploadAssetRepository).save(asset);
    }

    @Test
    void deletesUnreferencedAsset() {
        UploadAsset asset = asset(UploadAssetStatus.LINKED);
        when(uploadAssetRepository.findByPublicUrl(URL)).thenReturn(Optional.of(asset));

        service.deleteIfUnreferenced(UploadScope.PRODUCT_COVER, URL);

        verify(r2UploadService).deleteKey(UploadScope.PRODUCT_COVER, KEY);
        verify(uploadAssetRepository).delete(asset);
    }

    @Test
    void keepsReferencedAsset() {
        UploadAsset asset = asset(UploadAssetStatus.ORPHANED);
        when(uploadAssetRepository.findByPublicUrl(URL)).thenReturn(Optional.of(asset));
        when(productRepository.existsByImageUrl(URL)).thenReturn(true);

        service.deleteIfUnreferenced(UploadScope.PRODUCT_COVER, URL);

        verify(r2UploadService, never()).deleteKey(any(), any());
        assertThat(asset.getStatus()).isEqualTo(UploadAssetStatus.LINKED);
    }

    @Test
    void ignoresExternalUrl() {
        when(uploadAssetRepository.findByPublicUrl("https://deezer.com/cover.jpg")).thenReturn(Optional.empty());
        when(r2UploadService.extractManagedKey(UploadScope.PRODUCT_COVER, "https://deezer.com/cover.jpg"))
                .thenReturn(null);

        service.deleteIfUnreferenced(UploadScope.PRODUCT_COVER, "https://deezer.com/cover.jpg");

        verify(r2UploadService, never()).deleteKey(any(), any());
    }

    @Test
    void cleanupDeletesStaleUnreferencedAsset() {
        UploadAsset asset = asset(UploadAssetStatus.COMPLETED);
        when(uploadAssetRepository
                .findTop100ByStatusInAndUpdatedAtBeforeOrderByUpdatedAtAsc(any(), any()))
                .thenReturn(List.of(asset));

        service.cleanup();

        verify(r2UploadService).deleteKey(UploadScope.PRODUCT_COVER, KEY);
        verify(uploadAssetRepository).delete(asset);
    }

    private UploadAsset asset(UploadAssetStatus status) {
        return UploadAsset.builder()
                .objectKey(KEY)
                .publicUrl(URL)
                .scope(UploadScope.PRODUCT_COVER)
                .status(status)
                .build();
    }
}
