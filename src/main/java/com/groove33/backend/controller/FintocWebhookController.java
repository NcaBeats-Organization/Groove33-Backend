package com.groove33.backend.controller;

import com.groove33.backend.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@Tag(name = "Webhooks")
public class FintocWebhookController {

    private final OrderService orderService;

    @PostMapping("/fintoc")
    public ResponseEntity<Void> fintoc(@RequestBody String rawBody,
                                       @RequestHeader(value = "Fintoc-Signature", required = false) String signature) {
        orderService.processFintocWebhook(rawBody, signature);
        return ResponseEntity.ok().build();
    }
}
