package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.dto.response.WalletResponse;
import com.groove33.backend.service.WalletService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet")
@SecurityRequirement(name = "cookieAuth")
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public ResponseEntity<WalletResponse> get(Authentication authentication) {
        return ResponseEntity.ok(walletService.get(CurrentUser.id(authentication)));
    }
}
