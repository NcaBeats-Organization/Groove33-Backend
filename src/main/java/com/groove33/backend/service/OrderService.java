package com.groove33.backend.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.groove33.backend.common.PageResponse;
import com.groove33.backend.common.PriceCalculator;
import com.groove33.backend.config.AppProperties;
import com.groove33.backend.dto.request.CheckoutRequest;
import com.groove33.backend.dto.response.AdminOrderResponse;
import com.groove33.backend.dto.response.OrderResponse;
import com.groove33.backend.dto.response.PaymentStartResponse;
import com.groove33.backend.dto.response.VendorOrderResponse;
import com.groove33.backend.entity.CartItem;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderItem;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.Payment;
import com.groove33.backend.entity.PaymentEvent;
import com.groove33.backend.entity.PaymentStatus;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.Region;
import com.groove33.backend.entity.User;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.OrderMapper;
import com.groove33.backend.payment.FintocCheckout;
import com.groove33.backend.payment.FintocClient;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.PaymentEventRepository;
import com.groove33.backend.repository.PaymentRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final String FINTOC = "FINTOC";

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentEventRepository paymentEventRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
    private final CartService cartService;
    private final OrderMapper orderMapper;
    private final FintocClient fintocClient;
    private final ShippingService shippingService;
    private final OrderStatusService orderStatusService;
    private final AppProperties properties;
    private final ObjectMapper objectMapper;

    @Transactional
    public PaymentStartResponse checkout(Long userId, CheckoutRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        List<CartItem> cart = cartService.items(userId);
        if (cart.isEmpty()) {
            throw ApiException.badRequest("empty_cart", "Tu carrito está vacío.");
        }
        Region region = regionRepository.findById(request.shippingRegionId())
                .orElseThrow(() -> ApiException.badRequest("invalid_region", "Región inválida."));
        Comuna comuna = comunaRepository.findById(request.shippingComunaId())
                .orElseThrow(() -> ApiException.badRequest("invalid_comuna", "Comuna inválida."));
        if (!comuna.getRegion().getId().equals(region.getId())) {
            throw ApiException.badRequest("invalid_comuna", "La comuna no pertenece a la región.");
        }

        if (!fintocClient.configured()) {
            throw ApiException.badRequest("fintoc_not_configured",
                    "El pago con Fintoc no está disponible.");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart) {
            Product product = item.getProduct();
            if (!product.isActive() || product.getStock() < item.getQuantity()) {
                throw ApiException.conflict("insufficient_stock",
                        "No hay stock suficiente de " + product.getTitle() + ".");
            }
            subtotal = subtotal.add(finalPrice(product).multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        BigDecimal shipping = shippingService.costFor(subtotal);
        BigDecimal total = subtotal.add(shipping);

        Order order = Order.builder()
                .orderNumber(nextOrderNumber())
                .user(user)
                .status(OrderStatus.PENDING_PAYMENT)
                .subtotal(subtotal)
                .shippingCost(shipping)
                .total(total)
                .shippingRecipient(request.shippingRecipient().trim())
                .shippingPhone(request.shippingPhone())
                .shippingAddress(request.shippingAddress().trim())
                .shippingCity(request.shippingCity().trim())
                .shippingComuna(comuna)
                .notes(request.notes())
                .build();
        orderStatusService.initialize(order);

        for (CartItem item : cart) {
            Product product = item.getProduct();
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
            var seller = product.getSeller();
            order.addItem(OrderItem.builder()
                    .product(product)
                    .sku(product.getSku())
                    .title(product.getTitle())
                    .artist(product.getArtist())
                    .condition(product.getCondition())
                    .sellerId(seller == null ? null : seller.getId())
                    .sellerName(com.groove33.backend.common.SellerName.of(seller))
                    .unitPrice(finalPrice(product))
                    .quantity(item.getQuantity())
                    .subtotal(finalPrice(product).multiply(BigDecimal.valueOf(item.getQuantity())))
                    .build());
        }
        order = orderRepository.save(order);

        Payment payment = paymentRepository.save(Payment.builder()
                .order(order)
                .provider(FINTOC)
                .status(PaymentStatus.PENDING)
                .amount(total)
                .currency("CLP")
                .build());

        try {
            FintocCheckout checkout = fintocClient.createCheckout(order, total);
            payment.setProviderSessionId(checkout.sessionId());
            payment.setRedirectUrl(checkout.redirectUrl());
            payment.setRawResponse(checkout.rawResponse());
            paymentRepository.save(payment);
            return new PaymentStartResponse(order.getId(), order.getOrderNumber(), PaymentStatus.PENDING,
                    checkout.redirectUrl());
        } catch (RuntimeException ex) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(ex.getMessage());
            paymentRepository.save(payment);
            orderStatusService.transition(order, OrderStatus.PAYMENT_FAILED, "No pudimos iniciar el pago");
            orderRepository.save(order);
            restoreStock(order);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public OrderResponse getForUser(Long userId, String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> ApiException.notFound("Pedido no encontrado."));
        if (!order.getUser().getId().equals(userId)) {
            throw ApiException.forbidden("No puedes ver este pedido.");
        }
        Payment payment = paymentRepository.findFirstByOrderIdOrderByCreatedAtDesc(order.getId()).orElse(null);
        return orderMapper.toResponse(order, payment == null ? null : payment.getRedirectUrl());
    }

    @Transactional(readOnly = true)
    public AdminOrderResponse getForAdmin(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> ApiException.notFound("Pedido no encontrado."));
        return orderMapper.toAdminResponse(order);
    }

    @Transactional(readOnly = true)
    public VendorOrderResponse getForVendor(Long sellerId, String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> ApiException.notFound("Pedido no encontrado."));
        boolean hasSellerItems = order.getItems().stream()
                .anyMatch(item -> sellerId.equals(item.getSellerId()));
        if (!hasSellerItems) {
            throw ApiException.notFound("Pedido no encontrado.");
        }
        return orderMapper.toVendorResponse(order, sellerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> mine(Long userId, int page, int size) {
        Page<Order> result = orderRepository.findByUserIdOrderByCreatedAtDesc(userId,
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)));
        return PageResponse.from(result, order -> orderMapper.toResponse(order, null));
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminOrderResponse> all(int page, int size) {
        Page<Order> result = orderRepository.findAllByOrderByCreatedAtDesc(
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100)));
        return PageResponse.from(result, orderMapper::toAdminResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<VendorOrderResponse> vendor(Long sellerId, int page, int size) {
        Page<Order> result = orderRepository.findVendorOrders(sellerId,
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100)));
        return PageResponse.from(result, order -> orderMapper.toVendorResponse(order, sellerId));
    }

    @Transactional
    public void processFintocWebhook(String rawBody, String signatureHeader) {
        verifyFintocSignature(rawBody, signatureHeader);
        try {
            JsonNode event = objectMapper.readTree(rawBody);
            String eventId = event.path("id").asText("");
            if (eventId.isBlank()) {
                eventId = UUID.nameUUIDFromBytes(rawBody.getBytes(StandardCharsets.UTF_8)).toString();
            }
            if (paymentEventRepository.existsByProviderEventId(eventId)) return;
            String type = event.path("type").asText("");
            JsonNode data = event.path("data");
            String intentId = data.path("id").asText(null);
            Long orderId = data.path("metadata").path("order_id").asLong(0);
            if (orderId == 0) {
                orderId = paymentRepository.findByProviderPaymentIntentId(intentId)
                        .map(p -> p.getOrder().getId()).orElse(0L);
            }
            if (orderId == 0 && intentId != null) {
                JsonNode intent = fintocClient.getPaymentIntent(intentId);
                if (intent != null) {
                    orderId = intent.path("metadata").path("order_id").asLong(0);
                    if (orderId == 0) {
                        orderId = paymentRepository.findByProviderSessionId(intent.path("metadata").path("session_id").asText(""))
                                .map(p -> p.getOrder().getId()).orElse(0L);
                    }
                }
            }
            if (orderId == 0) {
                paymentEventRepository.save(PaymentEvent.builder()
                        .provider(FINTOC)
                        .providerEventId(eventId)
                        .type(type)
                        .payload(rawBody)
                        .processedAt(Instant.now())
                        .build());
                return;
            }
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> ApiException.notFound("Pedido no encontrado."));
            Payment payment = paymentRepository.findFirstByOrderIdOrderByCreatedAtDesc(orderId)
                    .orElseGet(() -> paymentRepository.save(Payment.builder()
                            .order(order)
                            .provider(FINTOC)
                            .status(PaymentStatus.PENDING)
                            .amount(order.getTotal())
                            .currency("CLP")
                            .build()));
            if (intentId != null) payment.setProviderPaymentIntentId(intentId);

            if (type.contains("succeeded")) {
                payment.setStatus(PaymentStatus.SUCCEEDED);
                payment.setPaidAt(Instant.now());
                orderStatusService.transition(order, OrderStatus.PAID, "Recibimos tu pago");
                cartService.clear(order.getUser().getId());
            } else if (type.contains("failed") || type.contains("cancel")) {
                if (order.getStatus() != OrderStatus.PAYMENT_FAILED
                        && order.getStatus() != OrderStatus.CANCELLED) {
                    restoreStock(order);
                }
                payment.setStatus(type.contains("cancel") ? PaymentStatus.CANCELLED : PaymentStatus.FAILED);
                payment.setFailureReason(type);
                orderStatusService.transition(order,
                        type.contains("cancel") ? OrderStatus.CANCELLED : OrderStatus.PAYMENT_FAILED,
                        "El pago no se completó");
            }
            paymentRepository.save(payment);
            orderRepository.save(order);
            paymentEventRepository.save(PaymentEvent.builder()
                    .provider(FINTOC)
                    .providerEventId(eventId)
                    .type(type)
                    .payload(rawBody)
                    .processedAt(Instant.now())
                    .build());
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("webhook_error", "No pudimos procesar el webhook.");
        }
    }

    public void verifyFintocSignature(String rawBody, String header) {
        String secret = properties.getFintoc().getWebhookSecret();
        if (secret == null || secret.isBlank()) {
            throw ApiException.badRequest("webhook_not_configured", "Webhook secret no configurado.");
        }
        if (header == null || header.isBlank()) {
            throw ApiException.unauthorized("Firma de webhook inválida.");
        }
        String timestamp = null;
        String signature = null;
        for (String part : header.split(",")) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length == 2 && "t".equals(kv[0])) timestamp = kv[1];
            if (kv.length == 2 && "v1".equals(kv[0])) signature = kv[1];
        }
        if (timestamp == null || signature == null) {
            throw ApiException.unauthorized("Firma de webhook inválida.");
        }
        try {
            long ts = Long.parseLong(timestamp);
            if (Math.abs(Instant.now().getEpochSecond() - ts) > 300) {
                throw ApiException.unauthorized("Webhook expirado.");
            }
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = HexFormat.of().formatHex(
                    mac.doFinal((timestamp + "." + rawBody).getBytes(StandardCharsets.UTF_8)));
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8))) {
                throw ApiException.unauthorized("Firma de webhook inválida.");
            }
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.unauthorized("Firma de webhook inválida.");
        }
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }
    }

    private BigDecimal finalPrice(Product product) {
        return PriceCalculator.finalPrice(product.getPrice(), product.getSalePrice());
    }

    private String nextOrderNumber() {
        for (int i = 0; i < 5; i++) {
            String candidate = "G33-" + (System.currentTimeMillis() % 100000000L)
                    + String.format("%02d", (int) (Math.random() * 100));
            if (orderRepository.findByOrderNumber(candidate).isEmpty()) return candidate;
        }
        return "G33-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String successUrl(String orderNumber) {
        return properties.getFintoc().getSuccessUrl() + "?order=" + orderNumber;
    }
}
