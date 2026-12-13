package com.groove33.backend.repository;

import com.groove33.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByActiveTrueOrderByPositionAsc();
    List<Category> findAllBySlugInAndActiveTrue(Collection<String> slugs);
    Optional<Category> findBySlugAndActiveTrue(String slug);
    Optional<Category> findByNameIgnoreCase(String name);
    boolean existsByImageUrl(String imageUrl);

    @Query("""
        select c.id, count(p.id)
        from Category c
        left join Product p on p.category.id = c.id and p.deletedAt is null
        where c.active = true
        group by c.id
        """)
    List<Object[]> countActiveProductsByCategory();
}
