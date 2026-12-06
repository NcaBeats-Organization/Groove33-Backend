package com.groove33.backend.service;

import com.groove33.backend.dto.response.ShippingQuoteResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ShippingService {

    private static final BigDecimal FREE_SHIPPING = new BigDecimal("60000");
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("4990");

    public ShippingQuoteResponse quote(BigDecimal subtotal) {
        BigDecimal safeSubtotal = subtotal == null ? BigDecimal.ZERO : subtotal.max(BigDecimal.ZERO);
        BigDecimal cost = safeSubtotal.signum() == 0 || safeSubtotal.compareTo(FREE_SHIPPING) >= 0
                ? BigDecimal.ZERO
                : STANDARD_SHIPPING;
        BigDecimal missingForFree = cost.signum() == 0
                ? BigDecimal.ZERO
                : FREE_SHIPPING.subtract(safeSubtotal);
        return new ShippingQuoteResponse(
                "Despacho a domicilio",
                cost,
                FREE_SHIPPING,
                missingForFree,
                2,
                4
        );
    }

    public BigDecimal costFor(BigDecimal subtotal) {
        return quote(subtotal).cost();
    }
}
