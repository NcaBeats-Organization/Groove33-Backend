package com.groove33.backend.controller;

import com.groove33.backend.dto.response.ComunaResponse;
import com.groove33.backend.dto.response.RegionResponse;
import com.groove33.backend.mapper.LocationMapper;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.RegionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Ubicaciones")
public class LocationController {

    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
    private final LocationMapper locationMapper;

    @GetMapping("/regions")
    @Operation(summary = "Regiones de Chile")
    public ResponseEntity<List<RegionResponse>> regions() {
        return ResponseEntity.ok(regionRepository.findAllByOrderByPositionAsc()
                .stream().map(locationMapper::toResponse).toList());
    }

    @GetMapping("/regions/{id}/comunas")
    @Operation(summary = "Comunas de una región")
    public ResponseEntity<List<ComunaResponse>> comunas(@PathVariable Long id) {
        return ResponseEntity.ok(comunaRepository.findByRegionIdOrderByPositionAscNameAsc(id)
                .stream().map(locationMapper::toResponse).toList());
    }
}
