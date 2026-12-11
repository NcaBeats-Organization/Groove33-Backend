package com.groove33.backend;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.entity.Role;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.upload.R2UploadService;
import com.groove33.backend.upload.UploadScope;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class R2UploadServiceTest {

    @Test
    void rejectsUploadsWhenR2IsNotConfigured() {
        R2UploadService service = new R2UploadService(new AppProperties());

        assertThatThrownBy(() -> service.presign(
                UploadScope.PRODUCT_COVER, "image/webp", 1000, Role.ADMIN))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("no está disponible");
    }

    @Test
    void rejectsScopeForWrongRole() {
        AppProperties properties = configuredProperties();
        R2UploadService service = new R2UploadService(properties);

        assertThatThrownBy(() -> service.presign(
                UploadScope.CATEGORY_IMAGE, "image/webp", 1000, Role.VENDEDOR))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("No puedes subir");
    }

    @Test
    void rejectsInvalidContentType() {
        R2UploadService service = new R2UploadService(configuredProperties());

        assertThatThrownBy(() -> service.presign(
                UploadScope.PRODUCT_COVER, "image/svg+xml", 1000, Role.ADMIN))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Tipo de archivo");
    }

    @Test
    void rejectsOversizedFiles() {
        R2UploadService service = new R2UploadService(configuredProperties());

        assertThatThrownBy(() -> service.presign(
                UploadScope.PRODUCT_COVER, "image/webp", 11L * 1024 * 1024, Role.ADMIN))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("tamaño permitido");
    }

    @Test
    void extractsOnlyManagedUploadUrls() {
        R2UploadService service = new R2UploadService(configuredProperties());

        assertThat(service.extractManagedKey(
                UploadScope.PRODUCT_COVER,
                "https://cdn.example.com/products/covers/11111111-1111-1111-1111-111111111111.webp"))
                .isEqualTo("products/covers/11111111-1111-1111-1111-111111111111.webp");
        assertThat(service.extractManagedKey(
                UploadScope.PRODUCT_COVER,
                "https://cdn.example.com/covers/G33-001.webp"))
                .isNull();
        assertThat(service.extractManagedKey(
                UploadScope.BLOG_COVER,
                "https://cdn.example.com/blogs/covers/mi-articulo.webp"))
                .isNull();
        assertThat(service.extractManagedKey(
                UploadScope.PRODUCT_COVER,
                "https://deezer.com/cover.jpg"))
                .isNull();
    }

    private AppProperties configuredProperties() {
        AppProperties properties = new AppProperties();
        properties.getR2().setAccountId("account");
        properties.getR2().setAccessKeyId("access");
        properties.getR2().setSecretAccessKey("secret");
        properties.getR2().setBucket("bucket");
        properties.getR2().setPublicBaseUrl("https://cdn.example.com");
        return properties;
    }
}
