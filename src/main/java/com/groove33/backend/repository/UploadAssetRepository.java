package com.groove33.backend.repository;

import com.groove33.backend.entity.UploadAsset;
import com.groove33.backend.entity.UploadAssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UploadAssetRepository extends JpaRepository<UploadAsset, Long> {
    Optional<UploadAsset> findByObjectKey(String objectKey);
    Optional<UploadAsset> findByPublicUrl(String publicUrl);

    List<UploadAsset> findTop100ByStatusInAndUpdatedAtBeforeOrderByUpdatedAtAsc(
            Collection<UploadAssetStatus> statuses,
            Instant cutoff);
}
