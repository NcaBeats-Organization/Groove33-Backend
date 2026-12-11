package com.groove33.backend;

import com.groove33.backend.dto.request.BlogRequest;
import com.groove33.backend.entity.BlogPost;
import com.groove33.backend.mapper.BlogMapper;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.service.BlogService;
import com.groove33.backend.upload.UploadScope;
import com.groove33.backend.upload.UploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BlogImageLifecycleTest {

    private static final String OLD_URL = "https://cdn.example.com/blogs/covers/11111111-1111-1111-1111-111111111111.webp";
    private static final String NEW_URL = "https://cdn.example.com/blogs/covers/22222222-2222-2222-2222-222222222222.webp";

    @Mock private BlogPostRepository blogRepository;
    @Mock private UserRepository userRepository;
    @Mock private BlogMapper blogMapper;
    @Mock private UploadService uploadService;

    private BlogService service;
    private BlogPost post;

    @BeforeEach
    void setUp() {
        service = new BlogService(blogRepository, userRepository, blogMapper, uploadService);
        post = BlogPost.builder()
                .title("Artículo")
                .imageUrl(OLD_URL)
                .build();
        post.setId(1L);
        when(blogRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(post));
        when(blogRepository.save(any(BlogPost.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void deletingBlogDeletesCover() {
        service.delete(1L);

        assertThat(post.getImageUrl()).isNull();
        verify(uploadService).deleteIfUnreferenced(UploadScope.BLOG_COVER, OLD_URL);
    }

    @Test
    void replacingBlogCoverDeletesPreviousOne() {
        service.update(1L, request(NEW_URL));

        verify(uploadService).markLinked(NEW_URL);
        verify(uploadService).deleteIfUnreferenced(UploadScope.BLOG_COVER, OLD_URL);
    }

    @Test
    void keepingSameBlogCoverDoesNotDeleteIt() {
        service.update(1L, request(OLD_URL));

        verify(uploadService).markLinked(OLD_URL);
        verify(uploadService, never()).deleteIfUnreferenced(any(), any());
    }

    private BlogRequest request(String imageUrl) {
        return new BlogRequest(
                "Artículo",
                "Resumen",
                "#111111",
                "#EFEAE0",
                imageUrl,
                "Contenido"
        );
    }
}
