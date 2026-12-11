package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.dto.request.CompleteUploadRequest;
import com.groove33.backend.dto.request.PresignUploadRequest;
import com.groove33.backend.dto.response.CompletedUploadResponse;
import com.groove33.backend.dto.response.PresignUploadResponse;
import com.groove33.backend.upload.UploadService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/uploads")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@SecurityRequirement(name = "cookieAuth")
@Tag(name = "Uploads")
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/presign")
    public ResponseEntity<PresignUploadResponse> presign(@Valid @RequestBody PresignUploadRequest request,
                                                         Authentication authentication) {
        return ResponseEntity.ok(uploadService.presign(
                request.scope(),
                request.contentType(),
                request.size(),
                CurrentUser.role(authentication),
                CurrentUser.id(authentication)
        ));
    }

    @PostMapping("/complete")
    public ResponseEntity<CompletedUploadResponse> complete(@Valid @RequestBody CompleteUploadRequest request,
                                                            Authentication authentication) {
        return ResponseEntity.ok(uploadService.complete(
                request.scope(),
                request.key(),
                CurrentUser.role(authentication),
                CurrentUser.id(authentication)
        ));
    }
}
