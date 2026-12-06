package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.dto.request.AddressRequest;
import com.groove33.backend.dto.response.AddressResponse;
import com.groove33.backend.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
@Tag(name = "Direcciones")
@SecurityRequirement(name = "cookieAuth")
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(addressService.list(CurrentUser.id(authentication)));
    }

    @PostMapping
    @Operation(summary = "Crear dirección")
    public ResponseEntity<AddressResponse> create(@Valid @RequestBody AddressRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(addressService.create(CurrentUser.id(authentication), request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar dirección")
    public ResponseEntity<AddressResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody AddressRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(addressService.update(CurrentUser.id(authentication), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar dirección")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        addressService.delete(CurrentUser.id(authentication), id);
        return ResponseEntity.noContent().build();
    }
}
