package com.groove33.backend.repository;

import com.groove33.backend.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegionRepository extends JpaRepository<Region, Long> {
    List<Region> findAllByOrderByPositionAsc();
    boolean existsByName(String name);
}
