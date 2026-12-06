package com.groove33.backend.common;

import com.groove33.backend.dto.response.ShippingQuoteResponse;
import com.groove33.backend.service.ShippingService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ShippingServiceTest {

    private final ShippingService service = new ShippingService();

    @Test
    void chargesFlatShippingBelowThreshold() {
        ShippingQuoteResponse quote = service.quote(new BigDecimal("50000"));
        assertThat(quote.cost()).isEqualByComparingTo("4990");
        assertThat(quote.missingForFree()).isEqualByComparingTo("10000");
        assertThat(quote.method()).isEqualTo("Despacho a domicilio");
    }

    @Test
    void offersFreeShippingAtThreshold() {
        ShippingQuoteResponse quote = service.quote(new BigDecimal("60000"));
        assertThat(quote.cost()).isEqualByComparingTo("0");
        assertThat(quote.missingForFree()).isEqualByComparingTo("0");
    }

    @Test
    void emptyCartHasNoShippingCost() {
        ShippingQuoteResponse quote = service.quote(BigDecimal.ZERO);
        assertThat(quote.cost()).isEqualByComparingTo("0");
        assertThat(quote.missingForFree()).isEqualByComparingTo("0");
    }
}
