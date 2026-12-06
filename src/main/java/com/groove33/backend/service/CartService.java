package com.groove33.backend.service;

import com.groove33.backend.dto.response.CartItemResponse;
import com.groove33.backend.dto.response.CartResponse;
import com.groove33.backend.entity.CartItem;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.User;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.CartMapper;
import com.groove33.backend.repository.CartItemRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;

    @Transactional(readOnly = true)
    public CartResponse get(Long userId) {
        List<CartItemResponse> items = cartRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(cartMapper::toResponse)
                .toList();
        int totalItems = items.stream().mapToInt(CartItemResponse::quantity).sum();
        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(items, totalItems, subtotal);
    }

    @Transactional
    public CartResponse add(Long userId, Long productId, int quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        if (product.getStock() <= 0) {
            throw ApiException.conflict("out_of_stock", "Producto sin stock.");
        }
        int requested = Math.max(1, quantity);
        CartItem item = cartRepository.findByUserIdAndProductId(userId, productId).orElse(null);
        if (item == null) {
            item = CartItem.builder()
                    .user(user)
                    .product(product)
                    .quantity(Math.min(requested, product.getStock()))
                    .build();
        } else {
            item.setQuantity(Math.min(product.getStock(), item.getQuantity() + requested));
        }
        cartRepository.save(item);
        return get(userId);
    }

    @Transactional
    public CartResponse addBySlug(Long userId, String slug, int quantity) {
        Product product = productRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado."));
        return add(userId, product.getId(), quantity);
    }

    @Transactional
    public CartResponse update(Long userId, Long productId, int quantity) {
        CartItem item = cartRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> ApiException.notFound("Producto no está en el carrito."));
        if (quantity <= 0) {
            cartRepository.delete(item);
        } else {
            item.setQuantity(Math.min(quantity, item.getProduct().getStock()));
            cartRepository.save(item);
        }
        return get(userId);
    }

    @Transactional
    public CartResponse remove(Long userId, Long productId) {
        cartRepository.findByUserIdAndProductId(userId, productId).ifPresent(cartRepository::delete);
        return get(userId);
    }

    @Transactional
    public void clear(Long userId) {
        cartRepository.deleteByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<CartItem> items(Long userId) {
        return cartRepository.findByUserIdOrderByCreatedAtAsc(userId);
    }
}
