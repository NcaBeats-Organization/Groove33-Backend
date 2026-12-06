package com.groove33.backend.repository;

import com.groove33.backend.entity.Comuna;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComunaRepository extends JpaRepository<Comuna, Long> {
    List<Comuna> findByRegionIdOrderByPositionAscNameAsc(Long regionId);
}
