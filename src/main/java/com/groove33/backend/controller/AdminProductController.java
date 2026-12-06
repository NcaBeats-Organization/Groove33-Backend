package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.ProductRequest;
import com.groove33.backend.dto.request.StockUpdateRequest;
import com.groove33.backend.dto.response.ProductResponse;
import com.groove33.backend.dto.response.ProductSummaryResponse;
import com.groove33.backend.service.ProductAdminService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/products")
@RequiredArgsConstructor
@Tag(name = "Admin - Productos")
@SecurityRequirement(name = "cookieAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductAdminService productAdminService;

    @GetMapping
    public ResponseEntity<PageResponse<ProductSummaryResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(productAdminService.adminList(page, size));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(productAdminService.create(request, CurrentUser.id(authentication), true));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ProductRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(productAdminService.update(id, request, CurrentUser.id(authentication), true));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductSummaryResponse> stock(@PathVariable Long id,
                                                        @Valid @RequestBody StockUpdateRequest request,
                                                        Authentication authentication) {
        return ResponseEntity.ok(productAdminService.updateStock(id, request, CurrentUser.id(authentication), true));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        productAdminService.delete(id, CurrentUser.id(authentication), true);
        return ResponseEntity.noContent().build();
    }
}
