package com.groove33.backend.controller;

import com.groove33.backend.dto.response.ShippingQuoteResponse;
import com.groove33.backend.service.ShippingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingService shippingService;

    @GetMapping("/quote")
    public ResponseEntity<ShippingQuoteResponse> quote(
            @RequestParam(defaultValue = "0") BigDecimal subtotal) {
        return ResponseEntity.ok(shippingService.quote(subtotal));
    }
}
