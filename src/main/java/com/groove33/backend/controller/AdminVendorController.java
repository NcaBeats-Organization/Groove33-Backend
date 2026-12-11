package com.groove33.backend.controller;

import com.groove33.backend.dto.request.AdminVendorRequest;
import com.groove33.backend.dto.response.AdminUserResponse;
import com.groove33.backend.service.AdminUserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/vendors")
@RequiredArgsConstructor
@Tag(name = "Admin - Vendedores")
@SecurityRequirement(name = "cookieAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminVendorController {

    private final AdminUserService adminUserService;

    @PostMapping
    public ResponseEntity<AdminUserResponse> create(@Valid @RequestBody AdminVendorRequest request) {
        return ResponseEntity.ok(adminUserService.createVendor(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminUserResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody AdminVendorRequest request) {
        return ResponseEntity.ok(adminUserService.updateVendor(id, request));
    }
}
