package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.dto.response.DashboardResponse;
import com.groove33.backend.dto.response.VendorOrderResponse;
import com.groove33.backend.service.DashboardService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vendor/dashboard")
@RequiredArgsConstructor
@Tag(name = "Vendedor - Dashboard")
@SecurityRequirement(name = "cookieAuth")
@PreAuthorize("hasAnyRole('VENDEDOR','ADMIN')")
public class VendorDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponse<VendorOrderResponse>> dashboard(
            @RequestParam(defaultValue = "28") int days,
            Authentication authentication) {
        return ResponseEntity.ok(dashboardService.vendor(CurrentUser.id(authentication), days));
    }
}
