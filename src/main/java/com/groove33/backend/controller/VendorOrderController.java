package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.response.VendorOrderResponse;
import com.groove33.backend.service.OrderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vendor/orders")
@RequiredArgsConstructor
@Tag(name = "Vendedor - Pedidos")
@SecurityRequirement(name = "cookieAuth")
@PreAuthorize("hasAnyRole('VENDEDOR','ADMIN')")
public class VendorOrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<PageResponse<VendorOrderResponse>> orders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        return ResponseEntity.ok(orderService.vendor(CurrentUser.id(authentication), page, size));
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<VendorOrderResponse> detail(
            @PathVariable String orderNumber,
            Authentication authentication) {
        return ResponseEntity.ok(orderService.getForVendor(CurrentUser.id(authentication), orderNumber));
    }
}
