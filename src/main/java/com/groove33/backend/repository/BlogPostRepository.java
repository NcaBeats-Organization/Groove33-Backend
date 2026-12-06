package com.groove33.backend.repository;

import com.groove33.backend.entity.BlogPost;
import com.groove33.backend.entity.BlogStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {
    Optional<BlogPost> findBySlugAndStatusAndDeletedAtIsNull(String slug, BlogStatus status);
    Optional<BlogPost> findByIdAndDeletedAtIsNull(Long id);
    boolean existsBySlugAndDeletedAtIsNull(String slug);

    @Query("""
        select b from BlogPost b
        where b.status = 'PUBLISHED' and b.deletedAt is null
          and (:category is null or b.category = :category)
          and (:q is null or lower(b.title) like lower(concat('%', cast(:q as string), '%')))
        order by b.publishedAt desc
        """)
    Page<BlogPost> searchPublished(@Param("category") String category, @Param("q") String q, Pageable pageable);

    @Query("""
        select b from BlogPost b
        where b.deletedAt is null
          and (:status is null or b.status = :status)
          and (:q is null or lower(b.title) like lower(concat('%', cast(:q as string), '%')))
        order by b.createdAt desc
        """)
    Page<BlogPost> searchAdmin(@Param("status") BlogStatus status, @Param("q") String q, Pageable pageable);

    List<BlogPost> findTop4ByStatusAndDeletedAtIsNullOrderByPublishedAtDesc(BlogStatus status);
}
