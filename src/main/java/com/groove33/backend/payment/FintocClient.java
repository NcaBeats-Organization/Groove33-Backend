package com.groove33.backend.payment;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.groove33.backend.config.AppProperties;
import com.groove33.backend.entity.Order;
import com.groove33.backend.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class FintocClient {

    private final AppProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public FintocClient(AppProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl(properties.getFintoc().getBaseUrl())
                .build();
    }

    public boolean configured() {
        return properties.getFintoc().getApiKey() != null
                && !properties.getFintoc().getApiKey().isBlank();
    }

    public FintocCheckout createCheckout(Order order, BigDecimal amount) {
        if (!configured()) {
            throw ApiException.badRequest("fintoc_not_configured",
                    "Falta configurar FINTOC_API_KEY en el backend.");
        }
        String success = properties.getFintoc().getSuccessUrl() + "?order=" + order.getOrderNumber();
        String cancel = properties.getFintoc().getCancelUrl() + "?order=" + order.getOrderNumber();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("flow", "payment");
        body.put("amount", amount.setScale(0, RoundingMode.HALF_UP).intValueExact());
        body.put("currency", "CLP");
        body.put("payment_method_types", List.of("bank_transfer"));
        body.put("customer_email", order.getUser().getEmail());
        body.put("success_url", success);
        body.put("cancel_url", cancel);
        body.put("metadata", Map.of(
                "order_id", order.getId(),
                "order_number", order.getOrderNumber()
        ));

        try {
            String raw = restClient.post()
                    .uri("/v2/checkout_sessions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", properties.getFintoc().getApiKey())
                    .body(body)
                    .retrieve()
                    .body(String.class);
            JsonNode json = objectMapper.readTree(raw);
            String id = json.path("id").asText(null);
            String redirect = json.path("redirect_url").asText(null);
            if (id == null || redirect == null) {
                throw new IllegalStateException("Respuesta Fintoc incompleta");
            }
            return new FintocCheckout(id, redirect, raw);
        } catch (Exception ex) {
            log.error("Error creando checkout Fintoc", ex);
            throw ApiException.badRequest("fintoc_error", "No pudimos iniciar el pago con Fintoc.");
        }
    }

    public JsonNode getPaymentIntent(String id) {
        if (!configured()) return null;
        try {
            String raw = restClient.get()
                    .uri("/v2/payment_intents/{id}", id)
                    .header("Authorization", properties.getFintoc().getApiKey())
                    .retrieve()
                    .body(String.class);
            return objectMapper.readTree(raw);
        } catch (Exception ex) {
            log.warn("No se pudo consultar payment intent {}", id, ex);
            return null;
        }
    }
}
