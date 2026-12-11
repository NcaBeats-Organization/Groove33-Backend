package com.groove33.backend.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String frontendUrl = "http://localhost:3000";
    private Cors cors = new Cors();
    private Jwt jwt = new Jwt();
    private Cookie cookie = new Cookie();
    private Seed seed = new Seed();
    private Fintoc fintoc = new Fintoc();
    private R2 r2 = new R2();
    private Uploads uploads = new Uploads();
    private DemoFulfillment demoFulfillment = new DemoFulfillment();

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:3000");
    }

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long accessTtlMs = 900_000;
        private long refreshTtlMs = 604_800_000;
    }

    @Getter
    @Setter
    public static class Cookie {
        private boolean secure = false;
        private String domain;
        private String accessSameSite = "Lax";
        private String refreshSameSite = "Strict";
    }

    @Getter
    @Setter
    public static class Seed {
        private boolean enabled = true;
    }

    @Getter
    @Setter
    public static class Fintoc {
        private String apiKey;
        private String webhookSecret;
        private String baseUrl = "https://api.fintoc.com";
        private String successUrl = "http://localhost:3000/pago/exitoso";
        private String cancelUrl = "http://localhost:3000/pago/fallido";
    }

    @Getter
    @Setter
    public static class R2 {
        private String accountId;
        private String accessKeyId;
        private String secretAccessKey;
        private String bucket = "groove33-vinyl-images";
        private String publicBaseUrl;
        private long uploadExpirationMinutes = 10;
    }

    @Getter
    @Setter
    public static class Uploads {
        private boolean cleanupEnabled = true;
        private Duration cleanupAfter = Duration.ofHours(24);
        private long cleanupIntervalMs = 3_600_000;
    }

    @Getter
    @Setter
    public static class DemoFulfillment {
        private boolean enabled = false;
        private long pollIntervalMs = 15000;
        private Duration stepDelay = Duration.ofSeconds(30);
    }
}
