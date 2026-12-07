package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.BlogRequest;
import com.groove33.backend.dto.response.BlogResponse;
import com.groove33.backend.dto.response.BlogSummaryResponse;
import com.groove33.backend.entity.BlogParagraph;
import com.groove33.backend.entity.BlogPost;
import com.groove33.backend.entity.BlogStatus;
import com.groove33.backend.entity.User;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.BlogMapper;
import com.groove33.backend.repository.BlogParagraphRepository;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogPostRepository blogRepository;
    private final BlogParagraphRepository paragraphRepository;
    private final UserRepository userRepository;
    private final BlogMapper blogMapper;

    @Transactional(readOnly = true)
    public PageResponse<BlogSummaryResponse> published(String q, int page, int size) {
        Page<BlogPost> result = blogRepository.searchPublished(
                blank(q),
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
        BlogStatus status = request.status() == null ? BlogStatus.DRAFT : request.status();
        User author = userRepository.findById(userId).orElse(null);
        BlogPost post = BlogPost.builder()
                .slug(uniqueSlug(request.title()))
                .title(request.title().trim())
                .excerpt(excerptFrom(request.paragraphs()))
                .status(status)
                .authorName(request.authorName().trim())
                .coverColor(request.coverColor() == null ? "#111111" : request.coverColor())
                .coverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor())
                .imageUrl(cleanUrl(request.imageUrl()))
                .quote(request.quote())
                .createdBy(author)
                .publishedAt(status == BlogStatus.PUBLISHED ? Instant.now() : null)
                .build();
        fillParagraphs(post, request);
        return blogMapper.toResponse(blogRepository.save(post));
    }

    @Transactional
    public BlogResponse update(Long id, BlogRequest request) {
        BlogPost post = find(id);
        post.setTitle(request.title().trim());
        post.setExcerpt(excerptFrom(request.paragraphs()));
        post.setAuthorName(request.authorName().trim());
        post.setCoverColor(request.coverColor() == null ? "#111111" : request.coverColor());
        post.setCoverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor());
        post.setImageUrl(cleanUrl(request.imageUrl()));
        post.setQuote(request.quote());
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

    private String uniqueSlug(String title) {
        String base = com.groove33.backend.common.Slugifier.slugify(title);
        String candidate = base;
        int suffix = 2;
        while (blogRepository.existsBySlug(candidate)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private String excerptFrom(List<String> paragraphs) {
        String text = paragraphs.stream()
                .filter(paragraph -> paragraph != null && !paragraph.isBlank())
                .findFirst()
                .orElse("")
                .trim()
                .replaceAll("\\s+", " ");

        if (text.length() <= 200) return text;

        int cut = text.lastIndexOf(' ', 200);
        return (cut > 0 ? text.substring(0, cut) : text.substring(0, 200)).trim() + "…";
    }

    private String cleanUrl(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
