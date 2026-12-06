package com.groove33.backend.repository;

import com.groove33.backend.entity.BlogParagraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BlogParagraphRepository extends JpaRepository<BlogParagraph, Long> {
    @Modifying
    @Query("delete from BlogParagraph p where p.blogPost.id = :postId")
    void deleteByBlogPostId(@Param("postId") Long postId);
}
