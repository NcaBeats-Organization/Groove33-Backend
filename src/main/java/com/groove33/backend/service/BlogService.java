package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.BlogRequest;
import com.groove33.backend.dto.response.BlogResponse;
import com.groove33.backend.dto.response.BlogSummaryResponse;
import com.groove33.backend.entity.BlogPost;
import com.groove33.backend.entity.User;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.BlogMapper;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.upload.UploadScope;
import com.groove33.backend.upload.UploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogPostRepository blogRepository;
    private final UserRepository userRepository;
    private final BlogMapper blogMapper;
    private final UploadService uploadService;

    @Transactional(readOnly = true)
    public PageResponse<BlogSummaryResponse> published(String q, int page, int size) {
        Page<BlogPost> result = blogRepository.searchPublished(
                blank(q),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 30)));
        return PageResponse.from(result, blogMapper::toSummary);
    }

    @Transactional(readOnly = true)
    public BlogResponse detail(String slug) {
        BlogPost post = blogRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> ApiException.notFound("Artículo no encontrado."));
        return blogMapper.toResponse(post);
    }

    @Transactional(readOnly = true)
    public PageResponse<BlogSummaryResponse> adminList(String q, int page, int size) {
        Page<BlogPost> result = blogRepository.searchAdmin(
                blank(q),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)));
        return PageResponse.from(result, blogMapper::toSummary);
    }

    @Transactional(readOnly = true)
    public BlogResponse adminDetail(Long id) {
        return blogMapper.toResponse(find(id));
    }

    @Transactional
    public BlogResponse create(BlogRequest request, Long userId) {
        User creator = userRepository.findById(userId).orElse(null);
        BlogPost post = BlogPost.builder()
                .slug(uniqueSlug(request.title()))
                .title(request.title().trim())
                .excerpt(request.excerpt().trim())
                .content(request.content().trim())
                .coverColor(request.coverColor() == null ? "#111111" : request.coverColor())
                .coverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor())
                .imageUrl(cleanUrl(request.imageUrl()))
                .createdBy(creator)
                .publishedAt(Instant.now())
                .build();
        BlogPost saved = blogRepository.save(post);
        uploadService.markLinked(saved.getImageUrl());
        return blogMapper.toResponse(saved);
    }

    @Transactional
    public BlogResponse update(Long id, BlogRequest request) {
        BlogPost post = find(id);
        String previousImageUrl = post.getImageUrl();
        post.setTitle(request.title().trim());
        post.setExcerpt(request.excerpt().trim());
        post.setContent(request.content().trim());
        post.setCoverColor(request.coverColor() == null ? "#111111" : request.coverColor());
        post.setCoverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor());
        post.setImageUrl(cleanUrl(request.imageUrl()));
        BlogPost saved = blogRepository.save(post);
        uploadService.markLinked(saved.getImageUrl());
        if (previousImageUrl != null && !previousImageUrl.equals(saved.getImageUrl())) {
            afterCommit(() -> uploadService.deleteIfUnreferenced(UploadScope.BLOG_COVER, previousImageUrl));
        }
        return blogMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        BlogPost post = find(id);
        String imageUrl = post.getImageUrl();
        post.setImageUrl(null);
        post.setDeletedAt(Instant.now());
        blogRepository.save(post);
        if (imageUrl != null) {
            afterCommit(() -> uploadService.deleteIfUnreferenced(UploadScope.BLOG_COVER, imageUrl));
        }
    }

    private BlogPost find(Long id) {
        return blogRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> ApiException.notFound("Artículo no encontrado."));
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String uniqueSlug(String title) {
        String base = com.groove33.backend.common.Slugifier.slugify(title);
        String candidate = base;
        int suffix = 2;
        while (blogRepository.existsBySlug(candidate)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private String cleanUrl(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        action.run();
                    } catch (RuntimeException exception) {
                        log.warn("No se pudo completar el borrado de la imagen anterior", exception);
                    }
                }
            });
        } else {
            action.run();
        }
    }
}
