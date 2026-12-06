package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.CheckoutRequest;
import com.groove33.backend.dto.response.OrderResponse;
import com.groove33.backend.dto.response.PaymentStartResponse;
import com.groove33.backend.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Pedidos")
@SecurityRequirement(name = "cookieAuth")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Crear pedido e iniciar pago Fintoc")
    public ResponseEntity<PaymentStartResponse> checkout(@Valid @RequestBody CheckoutRequest request,
                                                         Authentication authentication) {
        return ResponseEntity.ok(orderService.checkout(CurrentUser.id(authentication), request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> mine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ResponseEntity.ok(orderService.mine(CurrentUser.id(authentication), page, size));
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<OrderResponse> detail(@PathVariable String orderNumber, Authentication authentication) {
        return ResponseEntity.ok(orderService.getForUser(CurrentUser.id(authentication), orderNumber));
    }
}
