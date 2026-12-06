package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.dto.response.ProductSummaryResponse;
import com.groove33.backend.service.WishlistService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
@Tag(name = "Lista de deseos")
@SecurityRequirement(name = "cookieAuth")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<List<ProductSummaryResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(wishlistService.list(CurrentUser.id(authentication)));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<List<ProductSummaryResponse>> add(@PathVariable Long productId,
                                                            Authentication authentication) {
        return ResponseEntity.ok(wishlistService.add(CurrentUser.id(authentication), productId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<List<ProductSummaryResponse>> remove(@PathVariable Long productId,
                                                               Authentication authentication) {
        return ResponseEntity.ok(wishlistService.remove(CurrentUser.id(authentication), productId));
    }
}
