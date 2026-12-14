package com.groove33.backend;

import com.groove33.backend.entity.User;
import com.groove33.backend.payment.FintocCheckout;
import com.groove33.backend.payment.FintocClient;
import com.groove33.backend.repository.UserRepository;
import com.groove33.backend.security.CookieService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.seed.enabled=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private FintocClient fintocClient;

    @Test
    void featuredProductIsCurrentBestSeller() throws Exception {
        mockMvc.perform(get("/api/v1/products/featured"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("G33-004"));
    }

    @Test
    void loginCartCheckoutAndRoleDashboards() throws Exception {
        when(fintocClient.configured()).thenReturn(true);
        when(fintocClient.createCheckout(any(), any()))
                .thenReturn(new FintocCheckout("test-session", "https://fintoc.test/checkout", "{}"));

        Cookie[] clientCookies = login("cliente@gmail.com", "Cliente1");

        mockMvc.perform(get("/api/v1/auth/me").cookie(clientCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@gmail.com"))
                .andExpect(jsonPath("$.role").value("CLIENTE"));

        mockMvc.perform(get("/api/v1/addresses").cookie(clientCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].regionId").value(1))
                .andExpect(jsonPath("$[0].regionName").value("Metropolitana de Santiago"))
                .andExpect(jsonPath("$[0].comunaName").value("Santiago"));

        mockMvc.perform(get("/api/v1/orders/G33-1042").cookie(clientCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"))
                .andExpect(jsonPath("$.paymentStatus").value("SUCCEEDED"))
                .andExpect(jsonPath("$.trackingCode").value("G33-TRK-1042"))
                .andExpect(jsonPath("$.estimatedDeliveryAt").isNotEmpty())
                .andExpect(jsonPath("$.statusHistory.length()").value(4))
                .andExpect(jsonPath("$.items[0].productId").isNumber())
                .andExpect(jsonPath("$.items[0].sellerName").value("Surco Records"))
                .andExpect(jsonPath("$.items[0].imageUrl").isNotEmpty());

        mockMvc.perform(get("/api/v1/shipping/quote?subtotal=50000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.method").value("Despacho a domicilio"))
                .andExpect(jsonPath("$.cost").value(4990))
                .andExpect(jsonPath("$.missingForFree").value(10000));

        mockMvc.perform(get("/api/v1/shipping/quote?subtotal=70000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cost").value(0))
                .andExpect(jsonPath("$.missingForFree").value(0));

        mockMvc.perform(get("/api/v1/products?size=48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(48))
                .andExpect(jsonPath("$.totalElements").value(88));

        mockMvc.perform(get("/api/v1/products?onSale=true&size=48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12));

        mockMvc.perform(get("/api/v1/products/kind-of-blue-miles-davis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salePrice").value(27990.00))
                .andExpect(jsonPath("$.finalPrice").value(27990.00))
                .andExpect(jsonPath("$.discountPercent").value(15))
                .andExpect(jsonPath("$.sellerName").value("Surco Records"))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(get("/api/v1/products/discovery-daft-punk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.country").value("Francia"));

        mockMvc.perform(post("/api/v1/cart/by-slug")
                        .cookie(clientCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slug\":\"kind-of-blue-miles-davis\",\"quantity\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].finalPrice").value(27990.00))
                .andExpect(jsonPath("$.items[0].subtotal").value(27990.00))
                .andExpect(jsonPath("$.items[0].sellerName").value("Surco Records"))
                .andExpect(jsonPath("$.items[0].imageUrl").isNotEmpty());

        MvcResult checkout = mockMvc.perform(post("/api/v1/orders")
                        .cookie(clientCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shippingRecipient": "Nico Pérez",
                                  "shippingPhone": "+56912345678",
                                  "shippingAddress": "Av. Providencia 1234",
                                  "shippingCity": "Santiago",
                                  "shippingRegionId": 1,
                                  "shippingComunaId": 1,
                                  "notes": "Test"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"))
                .andExpect(jsonPath("$.redirectUrl").value("https://fintoc.test/checkout"))
                .andReturn();

        String orderNumber = tools.jackson.databind.json.JsonMapper.builder().build()
                .readTree(checkout.getResponse().getContentAsString())
                .path("orderNumber").asText();

        mockMvc.perform(get("/api/v1/orders/" + orderNumber).cookie(clientCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"))
                .andExpect(jsonPath("$.shippingRegion").value("Metropolitana de Santiago"))
                .andExpect(jsonPath("$.shippingComuna").value("Santiago"))
                .andExpect(jsonPath("$.items[0].sellerName").value("Surco Records"))
                .andExpect(jsonPath("$.statusHistory.length()").value(1));

        mockMvc.perform(get("/api/v1/cart").cookie(clientCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1));

        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");
        mockMvc.perform(get("/api/v1/admin/dashboard").cookie(adminCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders").isNumber())
                .andExpect(jsonPath("$.criticalStockThreshold").value(5));

        mockMvc.perform(get("/api/v1/admin/users").cookie(adminCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].active").value(true));

        Cookie[] vendorCookies = login("vendedor1@duoc.cl", "Vende123");
        MvcResult vendorProducts = mockMvc.perform(get("/api/v1/vendor/products").cookie(vendorCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.totalElements").value(31))
                .andExpect(jsonPath("$.content[0].sellerId").value(2))
                .andExpect(jsonPath("$.content[0].sellerName").value("Surco Records"))
                .andReturn();

        Cookie[] vendor2Cookies = login("vendedor2@duoc.cl", "Vende456");
        MvcResult vendor2Products = mockMvc.perform(get("/api/v1/vendor/products").cookie(vendor2Cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.totalElements").value(26))
                .andReturn();

        Cookie[] vendor3Cookies = login("vendedor3@duoc.cl", "Vende789");
        mockMvc.perform(get("/api/v1/vendor/products").cookie(vendor3Cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.totalElements").value(31))
                .andExpect(jsonPath("$.content[0].sellerName").value("Frecuencia Austral"));

        long ownProductId = json(vendorProducts).path("content").path(0).path("id").asLong();
        long foreignProductId = json(vendor2Products).path("content").path(0).path("id").asLong();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/v1/vendor/products/" + ownProductId + "/stock")
                        .cookie(vendorCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\":2}"))
                .andExpect(status().isOk());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/v1/vendor/products/" + foreignProductId + "/stock")
                        .cookie(vendorCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\":2}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendorOrderDetailIsScopedAndAdminDetailIncludesCustomerData() throws Exception {
        Cookie[] clientCookies = login("cliente@gmail.com", "Cliente1");
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");
        Cookie[] vendor1Cookies = login("vendedor1@duoc.cl", "Vende123");
        Cookie[] vendor3Cookies = login("vendedor3@duoc.cl", "Vende789");

        MvcResult vendorList = mockMvc.perform(get("/api/v1/vendor/orders").cookie(vendor1Cookies))
                .andExpect(status().isOk())
                .andReturn();

        tools.jackson.databind.JsonNode ownOrder = null;
        for (tools.jackson.databind.JsonNode order : json(vendorList).path("content")) {
            if ("G33-1042".equals(order.path("orderNumber").asText())) {
                ownOrder = order;
            }
            assertThat(order.path("shippingAddress").isMissingNode()).isTrue();
            assertThat(order.path("shippingPhone").isMissingNode()).isTrue();
            assertThat(order.path("customerEmail").isMissingNode()).isTrue();
            assertThat(order.path("total").isMissingNode()).isTrue();
            for (tools.jackson.databind.JsonNode item : order.path("items")) {
                assertThat(item.path("sellerName").isMissingNode()).isTrue();
            }
        }
        assertThat(ownOrder).isNotNull();
        assertThat(ownOrder.path("vendorSubtotal").asInt()).isEqualTo(32990);
        assertThat(ownOrder.path("vendorUnits").asInt()).isEqualTo(1);

        mockMvc.perform(get("/api/v1/vendor/orders/G33-1042").cookie(vendor1Cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value("G33-1042"))
                .andExpect(jsonPath("$.vendorSubtotal").isNumber())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Kind of Blue"))
                .andExpect(jsonPath("$.shippingAddress").doesNotExist())
                .andExpect(jsonPath("$.customerEmail").doesNotExist());

        mockMvc.perform(get("/api/v1/vendor/orders/G33-1042").cookie(vendor3Cookies))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/vendor/orders/G33-1042").cookie(clientCookies))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/orders/G33-1042").cookie(adminCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerEmail").value("cliente@gmail.com"))
                .andExpect(jsonPath("$.shippingAddress").value("Av. Providencia 1234, Depto 3"))
                .andExpect(jsonPath("$.items[0].sellerName").value("Surco Records"))
                .andExpect(jsonPath("$.paymentRedirectUrl").doesNotExist());

        mockMvc.perform(get("/api/v1/admin/orders/G33-1042").cookie(vendor1Cookies))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/vendor/dashboard").cookie(vendor1Cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenue").value(32990.00))
                .andExpect(jsonPath("$.recentOrders[0].vendorSubtotal").isNumber())
                .andExpect(jsonPath("$.recentOrders[0].shippingAddress").doesNotExist())
                .andExpect(jsonPath("$.recentOrders[0].customerEmail").doesNotExist());
    }

    @Test
    void staffCannotUseCart() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");
        mockMvc.perform(post("/api/v1/cart/by-slug")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slug\":\"kind-of-blue-miles-davis\",\"quantity\":1}"))
                .andExpect(status().isForbidden());

        Cookie[] vendorCookies = login("vendedor1@duoc.cl", "Vende123");
        mockMvc.perform(post("/api/v1/cart/by-slug")
                        .cookie(vendorCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slug\":\"kind-of-blue-miles-davis\",\"quantity\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void adminProductGetsAutoSkuAndSlug() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");

        mockMvc.perform(post("/api/v1/admin/products")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Producto Auto",
                                  "artist": "Test",
                                  "price": 9990,
                                  "stock": 1,
                                  "categoryId": 1,
                                  "condition": "M",
                                  "format": "LP 12\\"",
                                  "imageUrl": "https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/covers/test-auto.webp",
                                  "used": false,
                                  "sellerId": 2,
                                  "tracks": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("G33-089"))
                .andExpect(jsonPath("$.slug").value("producto-auto-test"))
                .andExpect(jsonPath("$.sellerName").value("Surco Records"));
    }

    @Test
    void productAndBlogRequireImage() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");

        mockMvc.perform(post("/api/v1/admin/products")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Producto sin imagen",
                                  "artist": "Test",
                                  "price": 10000,
                                  "stock": 1,
                                  "categoryId": 1,
                                  "condition": "M",
                                  "format": "LP 12\\"",
                                  "used": false,
                                  "sellerId": 2,
                                  "tracks": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.imageUrl").value("Imagen requerida"));

        mockMvc.perform(post("/api/v1/admin/blogs")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Blog sin imagen",
                                  "excerpt": "Resumen del blog sin imagen.",
                                  "coverColor": "#111111",
                                  "coverTextColor": "#EFEAE0",
                                  "content": "Párrafo de prueba."
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.imageUrl").value("Imagen requerida"));
    }

    @Test
    void adminMustAssignSellerAndCannotEditSellerProducts() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");

        mockMvc.perform(post("/api/v1/admin/products")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "G33-NOSELLER",
                                  "slug": "producto-sin-vendedor",
                                  "title": "Producto sin vendedor",
                                  "artist": "Test",
                                  "price": 9990,
                                  "stock": 1,
                                  "categoryId": 1,
                                  "condition": "M",
                                  "format": "LP 12\\"",
                                  "imageUrl": "https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/covers/test-no-seller.webp",
                                  "used": false,
                                  "tracks": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("seller_required"));

        mockMvc.perform(put("/api/v1/admin/products/1")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "G33-001",
                                  "slug": "kind-of-blue-miles-davis",
                                  "title": "Kind of Blue",
                                  "artist": "Miles Davis",
                                  "price": 32990,
                                  "salePrice": 27990,
                                  "stock": 6,
                                  "categoryId": 1,
                                  "condition": "M",
                                  "format": "LP 12\\"",
                                  "weight": "180 g",
                                  "rpm": "33⅓ RPM",
                                  "releaseYear": 1959,
                                  "label": "Columbia",
                                  "country": "Estados Unidos",
                                  "coverColor": "#2B3FBF",
                                  "coverTextColor": "#EFEAE0",
                                  "imageUrl": "https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/covers/kind-of-blue.webp",
                                  "used": false,
                                  "sellerId": 2,
                                  "tracks": []
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void adminCanCreateBlogWithoutSlugOrReadTime() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");
        String payload = """
                {
                  "title": "Prueba Slug Automático",
                  "excerpt": "Resumen manual de prueba.",
                  "coverColor": "#111111",
                  "coverTextColor": "#EFEAE0",
                  "imageUrl": "https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/test.webp",
                  "content": "Párrafo de prueba."
                }
                """;

        mockMvc.perform(post("/api/v1/admin/blogs")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("prueba-slug-automatico"))
                .andExpect(jsonPath("$.excerpt").value("Resumen manual de prueba."))
                .andExpect(jsonPath("$.content").value("Párrafo de prueba."))
                .andExpect(jsonPath("$.readTime").doesNotExist());

        mockMvc.perform(post("/api/v1/admin/blogs")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("prueba-slug-automatico-2"));
    }

    @Test
    void blogRequiresExcerpt() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");

        mockMvc.perform(post("/api/v1/admin/blogs")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Blog sin descripción",
                                  "coverColor": "#111111",
                                  "coverTextColor": "#EFEAE0",
                                  "imageUrl": "https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/test.webp",
                                  "content": "Párrafo de prueba."
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.excerpt").value("Descripción requerida"));
    }

    @Test
    @Transactional
    void adminCanCreateUserWithAddress() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");

        mockMvc.perform(post("/api/v1/admin/users")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "con-direccion@duoc.cl",
                                  "password": "Clave123",
                                  "run": "200000005",
                                  "firstName": "Con",
                                  "lastName": "Dirección",
                                  "phone": "+56911111111",
                                  "regionId": 1,
                                  "comunaId": 1,
                                  "address": "Av. Prueba 123",
                                  "active": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("con-direccion@duoc.cl"))
                .andExpect(jsonPath("$.profileCompleted").value(true))
                .andExpect(jsonPath("$.address").value("Av. Prueba 123"));
    }

    @Test
    @Transactional
    void adminCanCreateVendorWithCompanyName() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");

        mockMvc.perform(post("/api/v1/admin/vendors")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "nueva-tienda@duoc.cl",
                                  "password": "Clave123",
                                  "run": "200000005",
                                  "companyName": "Nueva Tienda",
                                  "firstName": "Nueva",
                                  "lastName": "Tienda",
                                  "phone": "+56922222222",
                                  "active": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nueva-tienda@duoc.cl"))
                .andExpect(jsonPath("$.role").value("VENDEDOR"))
                .andExpect(jsonPath("$.companyName").value("Nueva Tienda"));
    }

    @Test
    @Transactional
    void adminCanUpdateOwnCredentials() throws Exception {
        Cookie[] adminCookies = login("admin@duoc.cl", "Admin123");

        mockMvc.perform(put("/api/v1/auth/credentials")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin.actualizado@duoc.cl",
                                  "currentPassword": "Admin123",
                                  "newPassword": "Nueva123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin.actualizado@duoc.cl"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin.actualizado@duoc.cl\",\"password\":\"Nueva123\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin.actualizado@duoc.cl\",\"password\":\"Admin123\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/v1/auth/credentials")
                        .cookie(adminCookies)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin.actualizado@duoc.cl","currentPassword":"incorrecta"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void catalogFiltersByMultipleCategoriesAndSortsByFinalPrice() throws Exception {
        MvcResult multiple = mockMvc.perform(get("/api/v1/products")
                        .param("category", "jazz")
                        .param("category", "rock")
                        .param("size", "48"))
                .andExpect(status().isOk())
                .andReturn();

        tools.jackson.databind.JsonNode content = json(multiple).path("content");
        assertThat(content.size()).isGreaterThan(0);
        for (tools.jackson.databind.JsonNode product : content) {
            assertThat(product.path("categorySlug").asText()).isIn("jazz", "rock");
        }

        mockMvc.perform(get("/api/v1/products").param("category", "no-existe"))
                .andExpect(status().isNotFound());

        MvcResult sorted = mockMvc.perform(get("/api/v1/products")
                        .param("onSale", "true")
                        .param("sort", "precio-asc")
                        .param("size", "48"))
                .andExpect(status().isOk())
                .andReturn();

        tools.jackson.databind.JsonNode sortedContent = json(sorted).path("content");
        assertThat(sortedContent.size()).isGreaterThan(1);
        BigDecimal previous = BigDecimal.ZERO;
        for (tools.jackson.databind.JsonNode product : sortedContent) {
            BigDecimal current = product.path("finalPrice").decimalValue();
            assertThat(current).isGreaterThanOrEqualTo(previous);
            previous = current;
        }

        MvcResult descending = mockMvc.perform(get("/api/v1/products")
                        .param("onSale", "true")
                        .param("sort", "precio-desc")
                        .param("size", "48"))
                .andExpect(status().isOk())
                .andReturn();

        tools.jackson.databind.JsonNode descendingContent = json(descending).path("content");
        assertThat(descendingContent.size()).isGreaterThan(1);
        BigDecimal previousDescending = descendingContent.path(0).path("finalPrice").decimalValue();
        for (int index = 1; index < descendingContent.size(); index++) {
            BigDecimal current = descendingContent.path(index).path("finalPrice").decimalValue();
            assertThat(current).isLessThanOrEqualTo(previousDescending);
            previousDescending = current;
        }

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "1")
                        .param("size", "9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(9))
                .andExpect(jsonPath("$.content.length()").value(9))
                .andExpect(jsonPath("$.first").value(false));
    }

    @Test
    void sessionEndpointReportsAnonymousAuthenticatedAndRefreshableStates() throws Exception {
        mockMvc.perform(get("/api/v1/auth/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.canRefresh").value(false))
                .andExpect(jsonPath("$.user").value(org.hamcrest.Matchers.nullValue()));

        Cookie[] cookies = login("cliente@gmail.com", "Cliente1");

        mockMvc.perform(get("/api/v1/auth/session").cookie(cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.canRefresh").value(false))
                .andExpect(jsonPath("$.user.email").value("cliente@gmail.com"));

        Cookie refreshOnly = null;
        for (Cookie cookie : cookies) {
            if (CookieService.REFRESH_COOKIE.equals(cookie.getName())) {
                refreshOnly = cookie;
            }
        }
        assertThat(refreshOnly).isNotNull();

        mockMvc.perform(get("/api/v1/auth/session").cookie(refreshOnly))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.canRefresh").value(true))
                .andExpect(jsonPath("$.user").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    @Transactional
    void incompleteClientCannotUseProtectedEndpoints() throws Exception {
        User client = userRepository.findByEmailIgnoreCase("cliente@gmail.com").orElseThrow();
        client.setProfileCompleted(false);
        userRepository.save(client);

        Cookie[] cookies = login("cliente@gmail.com", "Cliente1");

        mockMvc.perform(get("/api/v1/cart").cookie(cookies))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("complete_profile_required"));

        mockMvc.perform(get("/api/v1/auth/session").cookie(cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.user.profileCompleted").value(false));

        mockMvc.perform(get("/api/v1/auth/me").cookie(cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileCompleted").value(false));
    }

    @Test
    @Transactional
    void deletedClientCanRegisterAgainWithSameEmailAndRun() throws Exception {
        Cookie[] clientCookies = login("cliente@gmail.com", "Cliente1");

        mockMvc.perform(delete("/api/v1/auth/account").cookie(clientCookies))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "cliente@gmail.com",
                                  "password": "Nueva123",
                                  "run": "123456785",
                                  "firstName": "Nico",
                                  "lastName": "Pérez",
                                  "phone": "+56912345678",
                                  "regionId": 1,
                                  "comunaId": 1,
                                  "address": "Av. Providencia 1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("cliente@gmail.com"));
    }

    @Test
    void addressResponseKeepsDefaultFlagAndRecipient() throws Exception {
        Cookie[] clientCookies = login("cliente@gmail.com", "Cliente1");

        mockMvc.perform(get("/api/v1/addresses").cookie(clientCookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isDefault").value(true))
                .andExpect(jsonPath("$[0].recipient").value("Nico Pérez"));
    }

    @Test
    void rejectsDisallowedDomainForNormalLogin() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"persona@outlook.com\",\"password\":\"1234\"}"))
                .andExpect(status().isBadRequest());
    }

    private tools.jackson.databind.JsonNode json(MvcResult result) throws Exception {
        return tools.jackson.databind.json.JsonMapper.builder().build()
                .readTree(result.getResponse().getContentAsString());
    }

    private Cookie[] login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value(email))
                .andReturn();
        Cookie access = null;
        Cookie refresh = null;
        for (Cookie cookie : result.getResponse().getCookies()) {
            if ("g33_access".equals(cookie.getName())) access = cookie;
            if ("g33_refresh".equals(cookie.getName())) refresh = cookie;
        }
        return new Cookie[]{access, refresh};
    }
}
