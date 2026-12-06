package com.groove33.backend.controller;

import com.groove33.backend.common.CurrentUser;
import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.BlogRequest;
import com.groove33.backend.dto.request.BlogStatusRequest;
import com.groove33.backend.dto.response.BlogResponse;
import com.groove33.backend.dto.response.BlogSummaryResponse;
import com.groove33.backend.entity.BlogStatus;
import com.groove33.backend.service.BlogService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/blogs")
@RequiredArgsConstructor
@Tag(name = "Admin - Blogs")
@SecurityRequirement(name = "cookieAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBlogController {

    private final BlogService blogService;

    @GetMapping
    public ResponseEntity<PageResponse<BlogSummaryResponse>> list(
            @RequestParam(required = false) BlogStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(blogService.adminList(status, q, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogResponse> detail(@PathVariable Long id) {
        return ResponseEntity.ok(blogService.adminDetail(id));
    }

    @PostMapping
    public ResponseEntity<BlogResponse> create(@Valid @RequestBody BlogRequest request,
                                               Authentication authentication) {
        return ResponseEntity.ok(blogService.create(request, CurrentUser.id(authentication)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody BlogRequest request) {
        return ResponseEntity.ok(blogService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<BlogResponse> status(@PathVariable Long id,
                                               @Valid @RequestBody BlogStatusRequest request) {
        return ResponseEntity.ok(blogService.status(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        blogService.archive(id);
        return ResponseEntity.noContent().build();
    }
}
