package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.dto.request.CartItemRequest;
import com.groove33.backend.dto.request.CartSlugRequest;
import com.groove33.backend.dto.response.CartResponse;
import com.groove33.backend.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Carrito")
@SecurityRequirement(name = "cookieAuth")
@PreAuthorize("hasRole('CLIENTE')")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> get(Authentication authentication) {
        return ResponseEntity.ok(cartService.get(CurrentUser.id(authentication)));
    }

    @PostMapping
    @Operation(summary = "Agregar producto al carrito")
    public ResponseEntity<CartResponse> add(@Valid @RequestBody CartItemRequest request,
                                            Authentication authentication) {
        return ResponseEntity.ok(cartService.add(CurrentUser.id(authentication), request.productId(), request.quantity()));
    }

    @PostMapping("/by-slug")
    @Operation(summary = "Agregar producto por slug")
    public ResponseEntity<CartResponse> addBySlug(@Valid @RequestBody CartSlugRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(cartService.addBySlug(CurrentUser.id(authentication), request.slug(), request.quantity()));
    }

    @PutMapping("/{productId}")
    @Operation(summary = "Cambiar cantidad")
    public ResponseEntity<CartResponse> update(@PathVariable Long productId,
                                               @Valid @RequestBody CartItemRequest request,
                                               Authentication authentication) {
        return ResponseEntity.ok(cartService.update(CurrentUser.id(authentication), productId, request.quantity()));
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "Quitar producto")
    public ResponseEntity<CartResponse> remove(@PathVariable Long productId, Authentication authentication) {
        return ResponseEntity.ok(cartService.remove(CurrentUser.id(authentication), productId));
    }

    @DeleteMapping
    @Operation(summary = "Vaciar carrito")
    public ResponseEntity<Void> clear(Authentication authentication) {
        cartService.clear(CurrentUser.id(authentication));
        return ResponseEntity.noContent().build();
    }
}
