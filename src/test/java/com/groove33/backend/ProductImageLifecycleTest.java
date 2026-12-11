package com.groove33.backend;

import com.groove33.backend.dto.request.ProductRequest;
import com.groove33.backend.entity.Category;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.User;
import com.groove33.backend.mapper.ProductMapper;
import com.groove33.backend.repository.CartItemRepository;
import com.groove33.backend.repository.CategoryRepository;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.ProductTrackRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.service.ProductAdminService;
import com.groove33.backend.upload.UploadScope;
import com.groove33.backend.upload.UploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductImageLifecycleTest {

    private static final String OLD_URL = "https://cdn.example.com/products/covers/11111111-1111-1111-1111-111111111111.webp";
    private static final String NEW_URL = "https://cdn.example.com/products/covers/22222222-2222-2222-2222-222222222222.webp";

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProductTrackRepository productTrackRepository;
    @Mock private ProductMapper productMapper;
    @Mock private OrderRepository orderRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private UploadService uploadService;

    private ProductAdminService service;
    private Product product;

    @BeforeEach
    void setUp() {
        service = new ProductAdminService(
                productRepository,
                categoryRepository,
                userRepository,
                productTrackRepository,
                productMapper,
                orderRepository,
                cartItemRepository,
                uploadService
        );
        User seller = User.builder().email("vendor@example.com").build();
        seller.setId(10L);
        product = Product.builder()
                .title("Disco")
                .artist("Artista")
                .imageUrl(OLD_URL)
                .price(new BigDecimal("9990"))
                .build();
        product.setId(1L);
        product.setSeller(seller);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void deletingProductWithoutOrdersDeletesImage() {
        when(orderRepository.countItemsByProductId(1L)).thenReturn(0L);

        service.delete(1L, 10L, false);

        assertThat(product.getImageUrl()).isNull();
        verify(cartItemRepository).deleteByProductId(1L);
        verify(uploadService).deleteIfUnreferenced(UploadScope.PRODUCT_COVER, OLD_URL);
        verify(uploadService, never()).markLinked(any());
    }

    @Test
    void deletingProductWithOrdersKeepsImage() {
        when(orderRepository.countItemsByProductId(1L)).thenReturn(2L);

        service.delete(1L, 10L, false);

        assertThat(product.getImageUrl()).isEqualTo(OLD_URL);
        verify(cartItemRepository).deleteByProductId(1L);
        verify(uploadService).markLinked(OLD_URL);
        verify(uploadService, never()).deleteIfUnreferenced(any(), any());
    }

    @Test
    void replacingProductImageDeletesPreviousOne() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category()));

        service.update(1L, request(NEW_URL), 10L, false);

        verify(uploadService).markLinked(NEW_URL);
        verify(uploadService).deleteIfUnreferenced(UploadScope.PRODUCT_COVER, OLD_URL);
    }

    @Test
    void keepingSameProductImageDoesNotDeleteIt() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category()));

        service.update(1L, request(OLD_URL), 10L, false);

        verify(uploadService).markLinked(OLD_URL);
        verify(uploadService, never()).deleteIfUnreferenced(any(), any());
    }

    private Category category() {
        Category category = Category.builder().build();
        category.setId(1L);
        return category;
    }

    private ProductRequest request(String imageUrl) {
        return new ProductRequest(
                "Disco",
                "Artista",
                null,
                new BigDecimal("9990"),
                null,
                1,
                1L,
                "M",
                "LP 12\"",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                imageUrl,
                false,
                null,
                null
        );
    }
}
