package com.groove33.backend.repository;

import com.groove33.backend.entity.BlogPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {
    Optional<BlogPost> findBySlugAndDeletedAtIsNull(String slug);
    Optional<BlogPost> findByIdAndDeletedAtIsNull(Long id);
    boolean existsBySlug(String slug);
    boolean existsByImageUrl(String imageUrl);

    @Query("""
        select b from BlogPost b
        where b.deletedAt is null
          and (:q is null or lower(b.title) like lower(concat('%', cast(:q as string), '%')))
        order by b.publishedAt desc
        """)
    Page<BlogPost> searchPublished(@Param("q") String q, Pageable pageable);

    @Query("""
        select b from BlogPost b
        where b.deletedAt is null
          and (:q is null or lower(b.title) like lower(concat('%', cast(:q as string), '%')))
        order by b.createdAt desc
        """)
    Page<BlogPost> searchAdmin(@Param("q") String q, Pageable pageable);
}
