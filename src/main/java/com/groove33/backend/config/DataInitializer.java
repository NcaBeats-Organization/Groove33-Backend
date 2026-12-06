package com.groove33.backend.config;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.groove33.backend.common.PriceCalculator;
import com.groove33.backend.entity.Address;
import com.groove33.backend.entity.BlogParagraph;
import com.groove33.backend.entity.BlogPost;
import com.groove33.backend.entity.BlogStatus;
import com.groove33.backend.entity.Category;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.ContactMessage;
import com.groove33.backend.entity.ContactStatus;
import com.groove33.backend.entity.NewsletterSubscriber;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderItem;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.Payment;
import com.groove33.backend.entity.PaymentStatus;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.ProductTrack;
import com.groove33.backend.entity.Region;
import com.groove33.backend.entity.Reservation;
import com.groove33.backend.entity.ReservationStatus;
import com.groove33.backend.entity.Role;
import com.groove33.backend.entity.User;
import com.groove33.backend.entity.UserProfile;
import com.groove33.backend.entity.Wallet;
import com.groove33.backend.entity.WalletTransaction;
import com.groove33.backend.entity.WalletTransactionType;
import com.groove33.backend.entity.WishlistItem;
import com.groove33.backend.repository.AddressRepository;
import com.groove33.backend.repository.BlogPostRepository;
import com.groove33.backend.repository.CategoryRepository;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.ContactMessageRepository;
import com.groove33.backend.repository.NewsletterSubscriberRepository;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.PaymentRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.ReservationRepository;
import com.groove33.backend.repository.UserProfileRepository;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.repository.WalletRepository;
import com.groove33.backend.repository.WalletTransactionRepository;
import com.groove33.backend.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@org.springframework.core.annotation.Order(100)
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final AppProperties properties;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final AddressRepository addressRepository;
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final BlogPostRepository blogRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final WishlistItemRepository wishlistRepository;
    private final ReservationRepository reservationRepository;
    private final NewsletterSubscriberRepository newsletterRepository;
    private final ContactMessageRepository contactRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (!properties.getSeed().isEnabled()) return;
        ensureReferenceData();
        if (userRepository.count() > 0 || productRepository.count() > 0) return;

        Region region = regionRepository.findAllByOrderByPositionAsc().stream()
                .filter(r -> r.getName().equals("Metropolitana de Santiago"))
                .findFirst().orElseThrow();
        Comuna comuna = comunaRepository.findByRegionIdOrderByPositionAscNameAsc(region.getId()).stream()
                .filter(c -> c.getName().equals("Santiago"))
                .findFirst().orElseThrow();

        User admin = createUser("admin@duoc.cl", "Admin123", Role.ADMIN,
                "190110222", "Administrador", "Groove33", region, comuna);
        User vendor1 = createUser("vendedor1@duoc.cl", "Vende123", Role.VENDEDOR,
                "186543211", "Valentina", "Pérez", region, comuna);
        User vendor2 = createUser("vendedor2@duoc.cl", "Vende456", Role.VENDEDOR,
                "185432106", "Diego", "Fuentes", region, comuna);
        User client = createUser("cliente@gmail.com", "Cliente1", Role.CLIENTE,
                "123456785", "Nico", "Pérez", region, comuna);
        createWallet(client, new BigDecimal("25000"));
        newsletter(client);
        newsletter(admin);

        Map<String, User> sellers = Map.of("vendor1", vendor1, "vendor2", vendor2);
        Map<String, Product> products = seedProducts(sellers);
        seedBlogs(admin, products);
        seedOrders(client, products);
        seedWishlist(client, products);
        seedReservation(client, products);
        contactRepository.save(ContactMessage.builder()
                .name("Camila Rojas")
                .email("camila@gmail.com")
                .subject("Consulta sobre un disco")
                .message("Hola, ¿tienen una copia de Blue Train en buen estado?")
                .status(ContactStatus.NEW)
                .build());

        log.info("Seed Groove33 listo: {} productos, {} blogs, usuario cliente {}", products.size(),
                blogRepository.count(), client.getEmail());
    }

    private void ensureReferenceData() {
        if (regionRepository.count() == 0) {
            Region region = regionRepository.save(Region.builder()
                    .name("Metropolitana de Santiago").code("RM").position(1).build());
            comunaRepository.save(Comuna.builder().name("Santiago").region(region).position(1).build());
        }
        if (categoryRepository.count() == 0) {
            String[][] categories = {
                    {"jazz", "Jazz", "#FF4A1C"}, {"rock", "Rock", "#111111"},
                    {"soul-funk", "Soul & Funk", "#D9D2C0"}, {"electronica", "Electrónica", "#2B3FBF"},
                    {"hip-hop", "Hip-hop", "#E4DDCC"}, {"latinoamerica", "Latinoamérica", "#FF4A1C"},
                    {"clasica", "Clásica", "#111111"}
            };
            int position = 1;
            for (String[] item : categories) {
                categoryRepository.save(Category.builder().slug(item[0]).name(item[1])
                        .color(item[2]).position(position++).active(true).build());
            }
        }
    }

    private User createUser(String email, String password, Role role, String run, String firstName,
                            String lastName, Region region, Comuna comuna) {
        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .active(true)
                .emailVerified(true)
                .profileCompleted(true)
                .build());
        profileRepository.save(UserProfile.builder()
                .user(user)
                .run(run)
                .firstName(firstName)
                .lastName(lastName)
                .phone("+56912345678")
                .newsletterOptIn(true)
                .priceAlertsOptIn(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build());
        addressRepository.save(Address.builder()
                .user(user)
                .label("Principal")
                .recipient(firstName + " " + lastName)
                .phone("+56912345678")
                .street("Av. Providencia 1234, Depto 3")
                .region(region)
                .comuna(comuna)
                .isDefault(true)
                .build());
        return user;
    }

    private void createWallet(User user, BigDecimal balance) {
        Wallet wallet = walletRepository.save(Wallet.builder()
                .user(user)
                .balance(balance)
                .updatedAt(Instant.now())
                .build());
        if (balance.compareTo(BigDecimal.ZERO) > 0) {
            walletTransactionRepository.save(WalletTransaction.builder()
                    .wallet(wallet)
                    .type(WalletTransactionType.TOPUP)
                    .amount(balance)
                    .balanceAfter(balance)
                    .description("Saldo de bienvenida Groove33")
                    .build());
        }
    }

    private void newsletter(User user) {
        newsletterRepository.save(NewsletterSubscriber.builder()
                .email(user.getEmail())
                .user(user)
                .active(true)
                .build());
    }

    private Map<String, Product> seedProducts(Map<String, User> sellers) throws Exception {
        List<ProductSeed> seeds = read("seed/products.json", new TypeReference<>() {
        });
        Map<String, Product> result = new HashMap<>();
        Map<String, Category> categories = new HashMap<>();
        categoryRepository.findAll().forEach(c -> categories.put(c.getSlug(), c));
        for (ProductSeed seed : seeds) {
            Category category = categories.get(seed.categorySlug());
            if (category == null) continue;
            Product product = Product.builder()
                    .sku(seed.sku())
                    .slug(seed.slug())
                    .title(seed.title())
                    .artist(seed.artist())
                    .description(seed.description())
                    .price(seed.price())
                    .salePrice(seed.salePrice())
                    .discountPercent(PriceCalculator.discountPercent(seed.price(), seed.salePrice()))
                    .stock(seed.stock())
                    .criticalStock(seed.criticalStock())
                    .category(category)
                    .condition(seed.condition())
                    .format(seed.format())
                    .weight(seed.weight())
                    .rpm(seed.rpm())
                    .releaseYear(seed.releaseYear())
                    .label(seed.label())
                    .country(seed.country())
                    .coverColor(seed.coverColor())
                    .coverTextColor(seed.coverTextColor())
                    .imageUrl(seed.imageUrl())
                    .used(seed.used())
                    .featured(seed.featured())
                    .active(true)
                    .seller(sellers.get(seed.sellerKey()))
                    .build();
            for (TrackSeed track : seed.tracks()) {
                product.getTracks().add(ProductTrack.builder()
                        .product(product)
                        .side(track.side())
                        .position(track.position())
                        .title(track.title())
                        .duration(track.duration())
                        .build());
            }
            result.put(product.getSku(), productRepository.save(product));
        }
        return result;
    }

    private void seedBlogs(User admin, Map<String, Product> products) throws Exception {
        List<BlogSeed> seeds = read("seed/blogs.json", new TypeReference<>() {
        });
        for (BlogSeed seed : seeds) {
            BlogPost post = BlogPost.builder()
                    .slug(seed.slug())
                    .title(seed.title())
                    .excerpt(seed.excerpt())
                    .category(seed.category())
                    .status(BlogStatus.PUBLISHED)
                    .authorName(seed.authorName())
                    .readTime(seed.readTime())
                    .coverColor(seed.coverColor())
                    .coverTextColor(seed.coverTextColor())
                    .quote(seed.quote())
                    .createdBy(admin)
                    .publishedAt(Instant.now().minus(seed.daysAgo(), ChronoUnit.DAYS))
                    .relatedProduct(seed.relatedProductSku() == null ? null : products.get(seed.relatedProductSku()))
                    .build();
            int position = 1;
            for (String paragraph : seed.paragraphs()) {
                post.addParagraph(BlogParagraph.builder().position(position++).body(paragraph).build());
            }
            blogRepository.save(post);
        }
    }

    private void seedOrders(User client, Map<String, Product> products) {
        createOrder("G33-1042", client, products.get("G33-001"), OrderStatus.SHIPPED,
                PaymentStatus.SUCCEEDED, "28 nov 2026");
        createOrder("G33-0987", client, products.get("G33-004"), OrderStatus.DELIVERED,
                PaymentStatus.SUCCEEDED, "12 oct 2026");
        createOrder("G33-0954", client, products.get("G33-006"), OrderStatus.PENDING_PAYMENT,
                PaymentStatus.PENDING, "03 sep 2026");
    }

    private void createOrder(String number, User user, Product product, OrderStatus status,
                             PaymentStatus paymentStatus, String ignoredDate) {
        if (product == null) return;
        BigDecimal unit = product.getPrice();
        BigDecimal subtotal = unit.multiply(BigDecimal.valueOf(1));
        Order order = Order.builder()
                .orderNumber(number)
                .user(user)
                .status(status)
                .paymentStatus(paymentStatus)
                .subtotal(subtotal)
                .shippingCost(BigDecimal.ZERO)
                .walletAmount(BigDecimal.ZERO)
                .gatewayAmount(subtotal)
                .total(subtotal)
                .shippingRecipient("Nico Pérez")
                .shippingPhone("+56912345678")
                .shippingAddress("Av. Providencia 1234, Depto 3")
                .shippingCity("Santiago")
                .shippingRegion(addressRepository.findByUserIdAndIsDefaultTrue(user.getId()).orElseThrow().getRegion())
                .shippingComuna(addressRepository.findByUserIdAndIsDefaultTrue(user.getId()).orElseThrow().getComuna())
                .build();
        order.addItem(OrderItem.builder()
                .product(product)
                .sku(product.getSku())
                .title(product.getTitle())
                .artist(product.getArtist())
                .condition(product.getCondition())
                .unitPrice(unit)
                .quantity(1)
                .subtotal(subtotal)
                .build());
        Order saved = orderRepository.save(order);
        if (paymentStatus == PaymentStatus.SUCCEEDED) {
            paymentRepository.save(Payment.builder()
                    .order(saved)
                    .provider("SIMULATED")
                    .status(PaymentStatus.SUCCEEDED)
                    .amount(subtotal)
                    .currency("CLP")
                    .paidAt(Instant.now())
                    .rawResponse("{\"seed\":true}")
                    .build());
        }
    }

    private void seedWishlist(User client, Map<String, Product> products) {
        for (String sku : List.of("G33-003", "G33-007", "G33-008")) {
            Product product = products.get(sku);
            if (product != null) {
                wishlistRepository.save(WishlistItem.builder().user(client).product(product).build());
            }
        }
    }

    private void seedReservation(User client, Map<String, Product> products) {
        Product product = products.get("G33-006");
        if (product == null) return;
        reservationRepository.save(Reservation.builder()
                .user(client)
                .product(product)
                .quantity(1)
                .status(ReservationStatus.PENDING)
                .expiresAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                .build());
    }

    private <T> T read(String path, TypeReference<T> type) throws Exception {
        try (InputStream stream = new ClassPathResource(path).getInputStream()) {
            return objectMapper.readValue(stream, type);
        }
    }

    public record ProductSeed(
            String sku, String slug, String title, String artist, String description,
            BigDecimal price, int discountPercent, BigDecimal salePrice, int stock, int criticalStock,
            String categorySlug, String condition, String format, String weight, String rpm,
            Integer releaseYear, String label, String country, String coverColor, String coverTextColor,
            String imageUrl, boolean used, boolean featured, String sellerKey, List<TrackSeed> tracks
    ) {
    }

    public record TrackSeed(String side, int position, String title, String duration) {
    }

    public record BlogSeed(
            String slug, String title, String excerpt, String category, String status,
            String authorName, int readTime, String coverColor, String coverTextColor,
            String quote, String relatedProductSku, List<String> paragraphs, int daysAgo
    ) {
    }
}
