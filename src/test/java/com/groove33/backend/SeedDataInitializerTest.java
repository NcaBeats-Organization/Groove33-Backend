package com.groove33.backend;

import com.groove33.backend.entity.Category;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.Region;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.CategoryRepository;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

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
    private WalletRepository walletRepository;

    @Test
    void seedsFrontendData() {
        assertThat(productRepository.count()).isEqualTo(25);
        assertThat(blogRepository.count()).isEqualTo(7);
        assertThat(userRepository.count()).isEqualTo(4);
        assertThat(orderRepository.count()).isEqualTo(3);
        assertThat(walletRepository.findById(userRepository.findByEmailIgnoreCase("cliente@gmail.com")
                .orElseThrow().getId()).orElseThrow().getBalance())
                .isEqualByComparingTo(new BigDecimal("25000.00"));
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
                        {"clasica", "Clásica", "#111111"}, {"reediciones", "Reediciones", "#D9D2C0"}
                }) {
                    categories.save(Category.builder().slug(item[0]).name(item[1])
                            .color(item[2]).position(1).active(true).build());
                }
            };
        }
    }
}
