package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.ProductRequest;
import com.groove33.backend.dto.request.StockUpdateRequest;
import com.groove33.backend.dto.response.ProductResponse;
import com.groove33.backend.dto.response.ProductSummaryResponse;
import com.groove33.backend.entity.Category;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.ProductTrack;
import com.groove33.backend.entity.Role;
import com.groove33.backend.entity.User;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.ProductMapper;
import com.groove33.backend.repository.CartItemRepository;
import com.groove33.backend.repository.CategoryRepository;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.ProductTrackRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.upload.UploadScope;
import com.groove33.backend.upload.UploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductAdminService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ProductTrackRepository productTrackRepository;
    private final ProductMapper productMapper;
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UploadService uploadService;

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> vendorList(Long sellerId, String q, int page, int size) {
        Page<Product> result = productRepository.searchBySeller(sellerId,
                q == null || q.isBlank() ? null : q.trim(),
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50),
                        Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result, productMapper::toSummary);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> adminList(int page, int size) {
        Page<Product> result = productRepository.findByDeletedAtIsNull(
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100),
                        Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result, productMapper::toSummary);
    }

    @Transactional
    public ProductResponse create(ProductRequest request, Long currentUserId, boolean admin) {
        Category category = category(request.categoryId());
        User seller = admin ? requireSeller(request.sellerId()) : user(currentUserId);
        BigDecimal price = validatedPrice(request.price());
        BigDecimal salePrice = validatedSalePrice(price, request.salePrice());
        Product product = Product.builder()
                .sku(nextSku())
                .slug(uniqueSlug(request.title(), request.artist()))
                .title(request.title().trim())
                .artist(request.artist().trim())
                .description(request.description())
                .price(price)
                .salePrice(salePrice)
                .stock(request.stock())
                .category(category)
                .condition(request.condition() == null ? "M" : request.condition())
                .format(request.format() == null ? "LP 12\"" : request.format())
                .weight(request.weight())
                .rpm(request.rpm())
                .releaseYear(request.releaseYear())
                .label(request.label())
                .country(request.country())
                .coverColor(request.coverColor() == null ? "#111111" : request.coverColor())
                .coverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor())
                .imageUrl(request.imageUrl())
                .used(request.used())
                .seller(seller)
                .build();
        addTracks(product, request);
        Product saved = productRepository.save(product);
        uploadService.markLinked(saved.getImageUrl());
        return productMapper.toResponse(saved);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request, Long currentUserId, boolean admin) {
        Product product = owned(id, currentUserId, admin);
        if (admin && product.getSeller() != null) {
            throw ApiException.forbidden("Los productos con vendedor solo pueden ser editados por el vendedor.");
        }
        String previousImageUrl = product.getImageUrl();
        product.setTitle(request.title().trim());
        product.setArtist(request.artist().trim());
        product.setDescription(request.description());
        BigDecimal price = validatedPrice(request.price());
        BigDecimal salePrice = validatedSalePrice(price, request.salePrice());
        product.setPrice(price);
        product.setSalePrice(salePrice);
        if (!admin || product.getSeller() == null) {
            product.setStock(request.stock());
        }
        product.setCategory(category(request.categoryId()));
        product.setCondition(request.condition() == null ? "M" : request.condition());
        product.setFormat(request.format() == null ? "LP 12\"" : request.format());
        product.setWeight(request.weight());
        product.setRpm(request.rpm());
        product.setReleaseYear(request.releaseYear());
        product.setLabel(request.label());
        product.setCountry(request.country());
        product.setCoverColor(request.coverColor() == null ? "#111111" : request.coverColor());
        product.setCoverTextColor(request.coverTextColor() == null ? "#EFEAE0" : request.coverTextColor());
        product.setImageUrl(request.imageUrl());
        product.setUsed(request.used());
        if (admin && request.sellerId() != null) {
            product.setSeller(requireSeller(request.sellerId()));
        }
        if (request.tracks() != null) {
            productTrackRepository.deleteByProductId(product.getId());
            product.getTracks().clear();
            addTracks(product, request);
        }
        Product saved = productRepository.save(product);
        uploadService.markLinked(saved.getImageUrl());
        if (previousImageUrl != null && !previousImageUrl.equals(saved.getImageUrl())) {
            afterCommit(() -> uploadService.deleteIfUnreferenced(UploadScope.PRODUCT_COVER, previousImageUrl));
        }
        return productMapper.toResponse(saved);
    }

    @Transactional
    public ProductSummaryResponse updateStock(Long id, StockUpdateRequest request, Long currentUserId, boolean admin) {
        Product product = owned(id, currentUserId, admin);
        if (admin && product.getSeller() != null) {
            throw ApiException.forbidden("El stock lo administra el vendedor asignado.");
        }
        product.setStock(request.stock());
        return productMapper.toSummary(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id, Long currentUserId, boolean admin) {
        Product product = owned(id, currentUserId, admin);
        String imageUrl = product.getImageUrl();
        boolean hasOrders = orderRepository.countItemsByProductId(id) > 0;
        cartItemRepository.deleteByProductId(id);
        if (hasOrders) {
            uploadService.markLinked(imageUrl);
        } else {
            product.setImageUrl(null);
        }
        product.setDeletedAt(Instant.now());
        productRepository.save(product);
        if (!hasOrders && imageUrl != null) {
            afterCommit(() -> uploadService.deleteIfUnreferenced(UploadScope.PRODUCT_COVER, imageUrl));
        }
    }

    private Product owned(Long id, Long currentUserId, boolean admin) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        if (!admin && (product.getSeller() == null || !product.getSeller().getId().equals(currentUserId))) {
            throw ApiException.forbidden("No puedes administrar este producto.");
        }
        return product;
    }

    private BigDecimal validatedPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw ApiException.badRequest("invalid_price", "El precio debe ser mayor a cero.");
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal validatedSalePrice(BigDecimal price, BigDecimal salePrice) {
        if (salePrice == null || salePrice.signum() <= 0) return null;
        if (salePrice.compareTo(price) >= 0) {
            throw ApiException.badRequest("invalid_sale_price", "El precio de oferta debe ser menor al precio normal.");
        }
        return salePrice.setScale(2, RoundingMode.HALF_UP);
    }

    private Category category(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> ApiException.badRequest("invalid_category", "Categoría inválida."));
    }

    private String nextSku() {
        int max = productRepository.findSkusStartingWith("G33-").stream()
                .map(sku -> sku.substring("G33-".length()))
                .filter(suffix -> suffix.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
        return "G33-" + String.format("%03d", max + 1);
    }

    private String uniqueSlug(String title, String artist) {
        String base = com.groove33.backend.common.Slugifier.slugify(title + " " + artist);
        String candidate = base;
        int suffix = 2;
        while (productRepository.existsBySlug(candidate)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private User requireSeller(Long id) {
        if (id == null) {
            throw ApiException.badRequest("seller_required", "Selecciona un vendedor.");
        }
        User user = user(id);
        if (user.getRole() != Role.VENDEDOR && user.getRole() != Role.ADMIN) {
            throw ApiException.badRequest("invalid_seller", "El vendedor no tiene permisos para vender.");
        }
        return user;
    }

    private User user(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
    }

    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        action.run();
                    } catch (RuntimeException exception) {
                        log.warn("No se pudo completar el borrado de la imagen anterior", exception);
                    }
                }
            });
        } else {
            action.run();
        }
    }

    private void addTracks(Product product, ProductRequest request) {
        if (request.tracks() == null) return;
        int position = 0;
        for (var track : request.tracks()) {
            position++;
            product.getTracks().add(ProductTrack.builder()
                    .product(product)
                    .side(track.side())
                    .position(track.position() > 0 ? track.position() : position)
                    .title(track.title().trim())
                    .duration(track.duration())
                    .build());
        }
    }
}
