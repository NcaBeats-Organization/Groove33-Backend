package com.groove33.backend.repository;

import com.groove33.backend.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = {"category", "seller"})
    Optional<Product> findBySlugAndDeletedAtIsNull(String slug);
    Optional<Product> findBySku(String sku);
    boolean existsBySlug(String slug);
    boolean existsByImageUrl(String imageUrl);

    @Query("select p.sku from Product p where p.sku like concat(:prefix, '%')")
    List<String> findSkusStartingWith(@Param("prefix") String prefix);
    Optional<Product> findByIdAndDeletedAtIsNull(Long id);
    @EntityGraph(attributePaths = {"category", "seller"})
    List<Product> findTop8ByDeletedAtIsNullOrderByCreatedAtDesc();
    @EntityGraph(attributePaths = {"category", "seller"})
    List<Product> findBySellerIdAndDeletedAtIsNullOrderByCreatedAtDesc(Long sellerId);
    long countBySellerEmailIgnoreCase(String email);
    long countByDeletedAtIsNullAndStockLessThanEqual(int stock);

    @EntityGraph(attributePaths = {"category", "seller"})
    @Query("""
        select p from Product p
        where p.deletedAt is null
          and (:categoryIds is null or p.category.id in :categoryIds)
          and (:q is null or lower(p.title) like lower(concat('%', cast(:q as string), '%'))
               or lower(p.artist) like lower(concat('%', cast(:q as string), '%')))
          and (:used is null or p.used = :used)
          and (:onSale = false or (p.salePrice is not null and p.salePrice > 0 and p.salePrice < p.price))
          and (:maxPrice is null or p.price <= :maxPrice)
        """)
    Page<Product> search(
            @Param("categoryIds") Collection<Long> categoryIds,
            @Param("q") String q,
            @Param("used") Boolean used,
            @Param("onSale") boolean onSale,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @EntityGraph(attributePaths = {"category", "seller"})
    @Query("""
        select p from Product p
        where p.deletedAt is null
          and (:categoryIds is null or p.category.id in :categoryIds)
          and (:q is null or lower(p.title) like lower(concat('%', cast(:q as string), '%'))
               or lower(p.artist) like lower(concat('%', cast(:q as string), '%')))
          and (:used is null or p.used = :used)
          and (:onSale = false or (p.salePrice is not null and p.salePrice > 0 and p.salePrice < p.price))
          and (:maxPrice is null or p.price <= :maxPrice)
        order by
          case
            when p.salePrice is not null and p.salePrice > 0 and p.salePrice < p.price
            then p.salePrice
            else p.price
          end asc,
          p.id asc
        """)
    Page<Product> searchByFinalPriceAsc(
            @Param("categoryIds") Collection<Long> categoryIds,
            @Param("q") String q,
            @Param("used") Boolean used,
            @Param("onSale") boolean onSale,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @EntityGraph(attributePaths = {"category", "seller"})
    @Query("""
        select p from Product p
        where p.deletedAt is null
          and (:categoryIds is null or p.category.id in :categoryIds)
          and (:q is null or lower(p.title) like lower(concat('%', cast(:q as string), '%'))
               or lower(p.artist) like lower(concat('%', cast(:q as string), '%')))
          and (:used is null or p.used = :used)
          and (:onSale = false or (p.salePrice is not null and p.salePrice > 0 and p.salePrice < p.price))
          and (:maxPrice is null or p.price <= :maxPrice)
        order by
          case
            when p.salePrice is not null and p.salePrice > 0 and p.salePrice < p.price
            then p.salePrice
            else p.price
          end desc,
          p.id asc
        """)
    Page<Product> searchByFinalPriceDesc(
            @Param("categoryIds") Collection<Long> categoryIds,
            @Param("q") String q,
            @Param("used") Boolean used,
            @Param("onSale") boolean onSale,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findForUpdate(@Param("id") Long id);

    @Query("select count(p) from Product p where p.deletedAt is null and p.category.id = :categoryId")
    long countActiveByCategoryId(@Param("categoryId") Long categoryId);

    @EntityGraph(attributePaths = {"category", "seller"})
    @Query("""
        select p from Product p
        where p.deletedAt is null and p.seller.id = :sellerId
          and (:q is null or lower(p.title) like lower(concat('%', cast(:q as string), '%'))
               or lower(p.artist) like lower(concat('%', cast(:q as string), '%')))
        """)
    Page<Product> searchBySeller(@Param("sellerId") Long sellerId, @Param("q") String q, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "seller"})
    Page<Product> findByDeletedAtIsNull(Pageable pageable);
}
