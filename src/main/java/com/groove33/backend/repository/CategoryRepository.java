package com.groove33.backend.repository;

import com.groove33.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByActiveTrueOrderByPositionAsc();
    Optional<Category> findBySlugAndActiveTrue(String slug);
    Optional<Category> findByNameIgnoreCase(String name);
    boolean existsByImageUrl(String imageUrl);
}
