package com.groove33.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

@Component
@Profile("!test")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.demo-fulfillment", name = "enabled", havingValue = "true")
public class DemoFulfillmentJob {

    private final DemoFulfillmentService service;

    @Scheduled(fixedDelayString = "${app.demo-fulfillment.poll-interval-ms:15000}")
    public void run() {
        service.advancePaidOrders();
    }
}
