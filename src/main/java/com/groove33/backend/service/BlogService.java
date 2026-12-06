package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.BlogRequest;
import com.groove33.backend.dto.response.BlogResponse;
import com.groove33.backend.dto.response.BlogSummaryResponse;
import com.groove33.backend.entity.BlogParagraph;
import com.groove33.backend.entity.BlogPost;
import com.groove33.backend.entity.BlogStatus;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.User;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.BlogMapper;
import com.groove33.backend.repository.BlogParagraphRepository;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogPostRepository blogRepository;
    private final BlogParagraphRepository paragraphRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final BlogMapper blogMapper;

    @Transactional(readOnly = true)
    public PageResponse<BlogSummaryResponse> published(String category, String q, int page, int size) {
        Page<BlogPost> result = blogRepository.searchPublished(
                blank(category), blank(q),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 30)));
        return PageResponse.from(result, blogMapper::toSummary);
    }

    @Transactional(readOnly = true)
    public BlogResponse detail(String slug) {
        BlogPost post = blogRepository.findBySlugAndStatusAndDeletedAtIsNull(slug, BlogStatus.PUBLISHED)
                .orElseThrow(() -> ApiException.notFound("Artículo no encontrado."));
        return blogMapper.toResponse(post);
    }

    @Transactional(readOnly = true)
    public PageResponse<BlogSummaryResponse> adminList(BlogStatus status, String q, int page, int size) {
        Page<BlogPost> result = blogRepository.searchAdmin(
                status, blank(q),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)));
        return PageResponse.from(result, blogMapper::toSummary);
    }

    @Transactional(readOnly = true)
    public BlogResponse adminDetail(Long id) {
        return blogMapper.toResponse(find(id));
    }

    @Transactional
    public BlogResponse create(BlogRequest request, Long userId) {
        if (blogRepository.existsBySlugAndDeletedAtIsNull(request.slug())) {
            throw ApiException.conflict("slug_exists", "Ese slug ya existe.");
        }
        BlogStatus status = request.status() == null ? BlogStatus.DRAFT : request.status();
        User author = userRepository.findById(userId).orElse(null);
        BlogPost post = BlogPost.builder()
                .slug(request.slug().trim())
                .title(request.title().trim())
                .excerpt(request.excerpt().trim())
                .category(request.category())
                .status(status)
                .authorName(request.authorName().trim())
                .readTime(request.readTime())
                .coverColor(request.coverColor() == null ? "#111111" : request.coverColor())
                .coverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor())
                .quote(request.quote())
                .relatedProduct(relatedProduct(request.relatedProductId()))
                .createdBy(author)
                .publishedAt(status == BlogStatus.PUBLISHED ? Instant.now() : null)
                .build();
        fillParagraphs(post, request);
        return blogMapper.toResponse(blogRepository.save(post));
    }

    @Transactional
    public BlogResponse update(Long id, BlogRequest request) {
        BlogPost post = find(id);
        post.setSlug(request.slug().trim());
        post.setTitle(request.title().trim());
        post.setExcerpt(request.excerpt().trim());
        post.setCategory(request.category());
        post.setAuthorName(request.authorName().trim());
        post.setReadTime(request.readTime());
        post.setCoverColor(request.coverColor() == null ? "#111111" : request.coverColor());
        post.setCoverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor());
        post.setQuote(request.quote());
        post.setRelatedProduct(relatedProduct(request.relatedProductId()));
        BlogStatus status = request.status() == null ? post.getStatus() : request.status();
        post.setStatus(status);
        if (status == BlogStatus.PUBLISHED && post.getPublishedAt() == null) {
            post.setPublishedAt(Instant.now());
        }
        paragraphRepository.deleteByBlogPostId(post.getId());
        post.getParagraphs().clear();
        fillParagraphs(post, request);
        return blogMapper.toResponse(blogRepository.save(post));
    }

    @Transactional
    public BlogResponse status(Long id, BlogStatus status) {
        BlogPost post = find(id);
        post.setStatus(status);
        if (status == BlogStatus.PUBLISHED && post.getPublishedAt() == null) {
            post.setPublishedAt(Instant.now());
        }
        return blogMapper.toResponse(blogRepository.save(post));
    }

    @Transactional
    public void archive(Long id) {
        BlogPost post = find(id);
        post.setStatus(BlogStatus.ARCHIVED);
        post.setDeletedAt(Instant.now());
        blogRepository.save(post);
    }

    private BlogPost find(Long id) {
        return blogRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> ApiException.notFound("Artículo no encontrado."));
    }

    private Product relatedProduct(Long id) {
        return id == null ? null : productRepository.findById(id)
                .orElseThrow(() -> ApiException.badRequest("invalid_product", "Producto relacionado inválido."));
    }

    private void fillParagraphs(BlogPost post, BlogRequest request) {
        int position = 1;
        for (String body : request.paragraphs()) {
            post.addParagraph(BlogParagraph.builder()
                    .position(position++)
                    .body(body.trim())
                    .build());
        }
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
