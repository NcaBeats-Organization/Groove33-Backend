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
@RequestMapping("/api/v1/vendor/products")
@RequiredArgsConstructor
@Tag(name = "Vendedor - Productos")
@SecurityRequirement(name = "cookieAuth")
@PreAuthorize("hasAnyRole('VENDEDOR','ADMIN')")
public class VendorProductController {

    private final ProductAdminService productAdminService;

    @GetMapping
    public ResponseEntity<PageResponse<ProductSummaryResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        return ResponseEntity.ok(productAdminService.vendorList(CurrentUser.id(authentication), q, page, size));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(productAdminService.create(request, CurrentUser.id(authentication), false));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ProductRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(productAdminService.update(id, request, CurrentUser.id(authentication), false));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductSummaryResponse> stock(@PathVariable Long id,
                                                        @Valid @RequestBody StockUpdateRequest request,
                                                        Authentication authentication) {
        return ResponseEntity.ok(productAdminService.updateStock(id, request, CurrentUser.id(authentication), false));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        productAdminService.delete(id, CurrentUser.id(authentication), false);
        return ResponseEntity.noContent().build();
    }
}
