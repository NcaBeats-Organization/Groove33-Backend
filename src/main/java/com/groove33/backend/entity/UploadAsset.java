package com.groove33.backend.entity;

import com.groove33.backend.upload.UploadScope;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "upload_assets")
public class UploadAsset extends AuditableEntity {

    @Column(name = "object_key", nullable = false, unique = true, length = 255)
    private String objectKey;

    @Column(name = "public_url", nullable = false, unique = true, length = 500)
    private String publicUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UploadScope scope;

    @Column(name = "uploaded_by")
    private Long uploadedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UploadAssetStatus status;
}
