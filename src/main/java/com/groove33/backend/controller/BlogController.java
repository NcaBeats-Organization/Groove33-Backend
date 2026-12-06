package com.groove33.backend.controller;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.response.BlogResponse;
import com.groove33.backend.dto.response.BlogSummaryResponse;
import com.groove33.backend.service.BlogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/blogs")
@RequiredArgsConstructor
@Tag(name = "Blogs")
public class BlogController {

    private final BlogService blogService;

    @GetMapping
    public ResponseEntity<PageResponse<BlogSummaryResponse>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        return ResponseEntity.ok(blogService.published(category, q, page, size));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<BlogResponse> detail(@PathVariable String slug) {
        return ResponseEntity.ok(blogService.detail(slug));
    }
}
