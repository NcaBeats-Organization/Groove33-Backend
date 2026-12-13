package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.response.CategoryResponse;
import com.groove33.backend.dto.response.ProductListResponse;
import com.groove33.backend.dto.response.ProductResponse;
import com.groove33.backend.dto.response.ProductSummaryResponse;
import com.groove33.backend.entity.Category;
import com.groove33.backend.entity.Product;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.CategoryMapper;
import com.groove33.backend.mapper.ProductMapper;
import com.groove33.backend.repository.CategoryRepository;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    @Transactional(readOnly = true)
    public ProductListResponse list(List<String> categorySlugs, String q, Boolean used, boolean onSale,
                                    BigDecimal maxPrice, int page, int size, String sort) {
        List<Long> categoryIds = categoryIds(categorySlugs);
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 48);
        String safeSort = sort == null ? "recientes" : sort;
        Page<Product> result;
        if ("precio-asc".equals(safeSort)) {
            result = productRepository.searchByFinalPriceAsc(
                    categoryIds, blankToNull(q), used, onSale, maxPrice,
                    PageRequest.of(safePage, safeSize));
        } else if ("precio-desc".equals(safeSort)) {
            result = productRepository.searchByFinalPriceDesc(
                    categoryIds, blankToNull(q), used, onSale, maxPrice,
                    PageRequest.of(safePage, safeSize));
        } else {
            result = productRepository.search(
                    categoryIds, blankToNull(q), used, onSale, maxPrice,
                    PageRequest.of(safePage, safeSize, sort(safeSort)));
        }
        return toList(result);
    }

    @Transactional(readOnly = true)
    public ProductResponse detail(String slug) {
        Product product = productRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> featured() {
        List<Product> bestSellers = orderRepository.findBestSellers(PageRequest.of(0, 1));
        if (!bestSellers.isEmpty()) {
            return bestSellers.stream().map(productMapper::toSummary).toList();
        }
        return productRepository.findTop8ByDeletedAtIsNullOrderByCreatedAtDesc()
                .stream().map(productMapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories() {
        Map<Long, Long> counts = categoryRepository.countActiveProductsByCategory().stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));
        return categoryRepository.findAllByActiveTrueOrderByPositionAsc().stream()
                .map(category -> categoryMapper.toResponse(category,
                        counts.getOrDefault(category.getId(), 0L)))
                .toList();
    }

    private ProductListResponse toList(Page<Product> page) {
        PageResponse<ProductSummaryResponse> mapped = PageResponse.from(page, productMapper::toSummary);
        return new ProductListResponse(mapped.content(), mapped.page(), mapped.size(),
                mapped.totalElements(), mapped.totalPages(), mapped.first(), mapped.last());
    }

    private List<Long> categoryIds(List<String> categorySlugs) {
        if (categorySlugs == null || categorySlugs.isEmpty()) return null;
        List<String> slugs = categorySlugs.stream()
                .filter(slug -> slug != null && !slug.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
        if (slugs.isEmpty()) return null;
        List<Category> categories = categoryRepository.findAllBySlugInAndActiveTrue(slugs);
        if (categories.size() != slugs.size()) {
            throw ApiException.notFound("Categoría no encontrada.");
        }
        return categories.stream().map(Category::getId).toList();
    }

    private Sort sort(String value) {
        return switch (value == null ? "recientes" : value) {
            case "artista" -> Sort.by(Sort.Direction.ASC, "artist")
                    .and(Sort.by(Sort.Direction.ASC, "id"));
            default -> Sort.by(Sort.Direction.DESC, "createdAt")
                    .and(Sort.by(Sort.Direction.ASC, "id"));
        };
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
