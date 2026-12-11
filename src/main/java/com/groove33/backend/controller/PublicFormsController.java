package com.groove33.backend.controller;

import com.groove33.backend.dto.request.ContactRequest;
import com.groove33.backend.service.ContactService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Formularios públicos")
public class PublicFormsController {

    private final ContactService contactService;

    @PostMapping("/contact")
    public ResponseEntity<Void> contact(@Valid @RequestBody ContactRequest request) {
        contactService.submit(request);
        return ResponseEntity.noContent().build();
    }
}
