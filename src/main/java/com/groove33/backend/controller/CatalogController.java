package com.groove33.backend.controller;

import com.groove33.backend.dto.response.CategoryResponse;
import com.groove33.backend.dto.response.ProductListResponse;
import com.groove33.backend.dto.response.ProductResponse;
import com.groove33.backend.dto.response.ProductSummaryResponse;
import com.groove33.backend.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Catálogo")
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping("/products")
    @Operation(summary = "Buscar productos con filtros")
    public ResponseEntity<ProductListResponse> products(
            @RequestParam(required = false) List<String> category,
            @RequestParam(required = false, name = "q") String query,
            @RequestParam(required = false) Boolean used,
            @RequestParam(defaultValue = "false") boolean onSale,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "recientes") String sort) {
        return ResponseEntity.ok(catalogService.list(category, query, used, onSale, maxPrice, page, size, sort));
    }

    @GetMapping("/products/featured")
    @Operation(summary = "Productos destacados")
    public ResponseEntity<List<ProductSummaryResponse>> featured() {
        return ResponseEntity.ok(catalogService.featured());
    }

    @GetMapping("/products/{slug}")
    @Operation(summary = "Detalle de producto")
    public ResponseEntity<ProductResponse> product(@PathVariable String slug) {
        return ResponseEntity.ok(catalogService.detail(slug));
    }

    @GetMapping("/categories")
    @Operation(summary = "Categorías con cantidad de discos")
    public ResponseEntity<List<CategoryResponse>> categories() {
        return ResponseEntity.ok(catalogService.categories());
    }
}
