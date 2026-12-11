package com.groove33.backend.upload;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.dto.response.CompletedUploadResponse;
import com.groove33.backend.dto.response.PresignUploadResponse;
import com.groove33.backend.entity.Role;
import com.groove33.backend.exception.ApiException;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class R2UploadService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/avif"
    );
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp",
            "image/avif", "avif"
    );

    private final AppProperties properties;
    private S3Presigner presigner;
    private S3Client s3Client;

    public boolean configured() {
        AppProperties.R2 r2 = properties.getR2();
        return r2.getAccountId() != null && !r2.getAccountId().isBlank()
                && r2.getAccessKeyId() != null && !r2.getAccessKeyId().isBlank()
                && r2.getSecretAccessKey() != null && !r2.getSecretAccessKey().isBlank()
                && r2.getBucket() != null && !r2.getBucket().isBlank()
                && r2.getPublicBaseUrl() != null && !r2.getPublicBaseUrl().isBlank();
    }

    public PresignUploadResponse presign(UploadScope scope, String contentType, long size, Role role) {
        requireConfigured();
        requireRole(scope, role);
        String normalizedType = normalizeContentType(contentType);
        if (!ALLOWED_TYPES.contains(normalizedType)) {
            throw ApiException.badRequest("invalid_content_type", "Tipo de archivo no permitido.");
        }
        if (size <= 0 || size > scope.maxBytes()) {
            throw ApiException.badRequest("invalid_size", "El archivo supera el tamaño permitido.");
        }

        String key = scope.prefix() + "/" + UUID.randomUUID() + "." + EXTENSIONS.get(normalizedType);
        Duration expiration = Duration.ofMinutes(Math.max(1, properties.getR2().getUploadExpirationMinutes()));

        PutObjectRequest putObject = PutObjectRequest.builder()
                .bucket(properties.getR2().getBucket())
                .key(key)
                .contentType(normalizedType)
                .contentLength(size)
                .build();
        PresignedPutObjectRequest presigned = presigner().presignPutObject(
                PutObjectPresignRequest.builder()
                        .signatureDuration(expiration)
                        .putObjectRequest(putObject)
                        .build()
        );

        return new PresignUploadResponse(
                presigned.url().toString(),
                key,
                publicUrl(key),
                Instant.now().plus(expiration),
                Map.of("Content-Type", normalizedType)
        );
    }

    public CompletedUploadResponse complete(UploadScope scope, String key, Role role) {
        requireConfigured();
        requireRole(scope, role);
        requireValidKey(scope, key);

        try {
            HeadObjectResponse head = s3().headObject(HeadObjectRequest.builder()
                    .bucket(properties.getR2().getBucket())
                    .key(key)
                    .build());

            String contentType = normalizeContentType(head.contentType());
            long size = head.contentLength() == null ? 0 : head.contentLength();
            if (!ALLOWED_TYPES.contains(contentType) || size <= 0 || size > scope.maxBytes()) {
                deleteObject(key);
                throw ApiException.badRequest("invalid_upload",
                        "El archivo subido no cumple con el tipo o tamaño permitido.");
            }
            return new CompletedUploadResponse(key, publicUrl(key));
        } catch (ApiException exception) {
            throw exception;
        } catch (S3Exception exception) {
            throw ApiException.badRequest("upload_not_found", "No encontramos el archivo subido.");
        }
    }

    /**
     * Borra un objeto previamente subido. No valida el rol: lo usan el ciclo de vida
     * de productos/blogs y el job de limpieza, que ya verificaron el scope.
     */
    public void deleteKey(UploadScope scope, String key) {
        requireConfigured();
        requireValidKey(scope, key);
        s3().deleteObject(DeleteObjectRequest.builder()
                .bucket(properties.getR2().getBucket())
                .key(key)
                .build());
    }

    /**
     * Extrae la key solo si la URL pertenece al prefijo gestionado del scope.
     * Devuelve null para URLs externas o para seeds con nombre no UUID.
     */
    public String extractManagedKey(UploadScope scope, String publicUrl) {
        AppProperties.R2 r2 = properties.getR2();
        if (publicUrl == null || r2.getPublicBaseUrl() == null || r2.getPublicBaseUrl().isBlank()) {
            return null;
        }
        String base = r2.getPublicBaseUrl().replaceAll("/+$", "");
        String prefix = base + "/" + scope.prefix() + "/";
        String clean = publicUrl.split("[?#]", 2)[0];
        if (!clean.startsWith(prefix)) return null;
        String key = clean.substring(base.length() + 1);
        return isValidKey(scope, key) ? key : null;
    }

    private void deleteObject(String key) {
        try {
            s3().deleteObject(DeleteObjectRequest.builder()
                    .bucket(properties.getR2().getBucket())
                    .key(key)
                    .build());
        } catch (RuntimeException exception) {
            log.warn("No se pudo borrar el objeto inválido {}", key, exception);
        }
    }

    private void requireConfigured() {
        if (!configured()) {
            throw ApiException.badRequest("uploads_not_configured", "La subida de archivos no está disponible.");
        }
    }

    private void requireRole(UploadScope scope, Role role) {
        if (!scope.allows(role)) {
            throw ApiException.forbidden("No puedes subir archivos para este recurso.");
        }
    }

    private void requireValidKey(UploadScope scope, String key) {
        if (!isValidKey(scope, key)) {
            throw ApiException.badRequest("invalid_upload_key", "La clave del archivo no es válida.");
        }
    }

    private boolean isValidKey(UploadScope scope, String key) {
        String pattern = "^" + Pattern.quote(scope.prefix())
                + "/[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.(jpg|jpeg|png|webp|avif)$";
        return key != null && Pattern.matches(pattern, key);
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null) return "";
        int separator = contentType.indexOf(';');
        return (separator >= 0 ? contentType.substring(0, separator) : contentType).trim().toLowerCase();
    }

    private String publicUrl(String key) {
        return properties.getR2().getPublicBaseUrl().replaceAll("/+$", "") + "/" + key;
    }

    private String endpoint() {
        return "https://" + properties.getR2().getAccountId() + ".r2.cloudflarestorage.com";
    }

    private StaticCredentialsProvider credentials() {
        return StaticCredentialsProvider.create(AwsBasicCredentials.create(
                properties.getR2().getAccessKeyId(),
                properties.getR2().getSecretAccessKey()
        ));
    }

    private S3Configuration s3Configuration() {
        return S3Configuration.builder()
                .pathStyleAccessEnabled(true)
                .chunkedEncodingEnabled(false)
                .build();
    }

    private S3Presigner presigner() {
        if (presigner == null) {
            presigner = S3Presigner.builder()
                    .endpointOverride(URI.create(endpoint()))
                    .credentialsProvider(credentials())
                    .region(Region.of("auto"))
                    .serviceConfiguration(s3Configuration())
                    .build();
        }
        return presigner;
    }

    private S3Client s3() {
        if (s3Client == null) {
            s3Client = S3Client.builder()
                    .endpointOverride(URI.create(endpoint()))
                    .credentialsProvider(credentials())
                    .region(Region.of("auto"))
                    .serviceConfiguration(s3Configuration())
                    .build();
        }
        return s3Client;
    }

    @PreDestroy
    void close() {
        if (presigner != null) presigner.close();
        if (s3Client != null) s3Client.close();
    }
}
