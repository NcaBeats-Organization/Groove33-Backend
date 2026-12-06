package com.groove33.backend.repository;

import com.groove33.backend.entity.ProductTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductTrackRepository extends JpaRepository<ProductTrack, Long> {
    @Modifying
    @Query("delete from ProductTrack t where t.product.id = :productId")
    void deleteByProductId(@Param("productId") Long productId);
}
