package com.groove33.backend.service;

import com.groove33.backend.dto.response.ProductSummaryResponse;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.User;
import com.groove33.backend.entity.WishlistItem;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.ProductMapper;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductMapper productMapper;

    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> list(Long userId) {
        return wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(WishlistItem::getProduct)
                .map(productMapper::toSummary)
                .toList();
    }

    @Transactional
    public List<ProductSummaryResponse> add(Long userId, Long productId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            wishlistRepository.save(WishlistItem.builder().user(user).product(product).build());
        }
        return list(userId);
    }

    @Transactional
    public List<ProductSummaryResponse> remove(Long userId, Long productId) {
        wishlistRepository.findByUserIdAndProductId(userId, productId)
                .ifPresent(wishlistRepository::delete);
        return list(userId);
    }
}
