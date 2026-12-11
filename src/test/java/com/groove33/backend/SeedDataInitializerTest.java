package com.groove33.backend;

import com.groove33.backend.entity.Category;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.Region;
import com.groove33.backend.repository.AddressRepository;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.CategoryRepository;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.UserProfileRepository;
import com.groove33.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;


import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "app.seed.enabled=true")
@ActiveProfiles("test")
class SeedDataInitializerTest {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private BlogPostRepository blogRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserProfileRepository userProfileRepository;
    @Autowired
    private AddressRepository addressRepository;

    @Test
    void seedsFrontendData() {
        assertThat(productRepository.count()).isEqualTo(88);
        assertThat(blogRepository.count()).isEqualTo(7);
        assertThat(userRepository.count()).isEqualTo(5);
        assertThat(userRepository.findByEmailIgnoreCase("vendedor3@duoc.cl")).isPresent();
        assertThat(productRepository.countBySellerEmailIgnoreCase("vendedor1@duoc.cl")).isEqualTo(31);
        assertThat(productRepository.countBySellerEmailIgnoreCase("vendedor2@duoc.cl")).isEqualTo(26);
        assertThat(productRepository.countBySellerEmailIgnoreCase("vendedor3@duoc.cl")).isEqualTo(31);
        assertThat(orderRepository.count()).isEqualTo(3);
        assertThat(orderRepository.findBestSellers(PageRequest.of(0, 1)))
                .extracting(product -> product.getSku())
                .containsExactly("G33-004");
        assertThat(productRepository.findBySku("G33-088")).isPresent();
        assertThat(categoryRepository.findBySlugAndActiveTrue("metal")).isPresent();
        assertThat(categoryRepository.findBySlugAndActiveTrue("clasica")).isEmpty();

        var admin = userRepository.findByEmailIgnoreCase("admin@duoc.cl").orElseThrow();
        assertThat(userProfileRepository.findById(admin.getId())).isEmpty();
        assertThat(addressRepository.findByUserIdAndIsDefaultTrue(admin.getId())).isEmpty();
    }

    @TestConfiguration
    static class ReferenceDataConfig {
        @Bean
        @Order(0)
        ApplicationRunner referenceData(RegionRepository regions, ComunaRepository comunas,
                                        CategoryRepository categories) {
            return args -> {
                Region region = regions.save(Region.builder().name("Metropolitana de Santiago")
                        .code("RM").position(1).build());
                comunas.save(Comuna.builder().name("Santiago").region(region).position(1).build());
                for (String[] item : new String[][]{
                        {"jazz", "Jazz", "#FF4A1C"}, {"rock", "Rock", "#111111"},
                        {"soul-funk", "Soul & Funk", "#D9D2C0"}, {"electronica", "Electrónica", "#2B3FBF"},
                        {"hip-hop", "Hip-hop", "#E4DDCC"}, {"latinoamerica", "Latinoamérica", "#FF4A1C"},
                        {"metal", "Metal", "#3B3B3B"}, {"pop", "Pop", "#F2C4D8"},
                        {"punk", "Punk", "#FF4A1C"}, {"reggae", "Reggae", "#2E7D32"},
                        {"blues", "Blues", "#2B3FBF"}, {"indie", "Indie & Alternativo", "#E4DDCC"}
                }) {
                    categories.save(Category.builder().slug(item[0]).name(item[1])
                            .color(item[2]).position(1).active(true).build());
                }
            };
        }
    }
}
