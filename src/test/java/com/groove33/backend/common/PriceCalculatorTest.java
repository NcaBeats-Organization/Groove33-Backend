package com.groove33.backend.common;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PriceCalculatorTest {

    @Test
    void usesExplicitSalePriceWhenPresent() {
        assertEquals(
                new BigDecimal("27990.00"),
                PriceCalculator.finalPrice(new BigDecimal("32990.00"), new BigDecimal("27990.00")));
    }

    @Test
    void fallsBackToRegularPriceWithoutSalePrice() {
        assertEquals(
                new BigDecimal("32990.00"),
                PriceCalculator.finalPrice(new BigDecimal("32990.00"), null));
    }

    @Test
    void calculatesTruthfulDiscountFromPrices() {
        assertEquals(
                15,
                PriceCalculator.discountPercent(
                        new BigDecimal("32990.00"),
                        new BigDecimal("27990.00")));
        assertEquals(
                17,
                PriceCalculator.discountPercent(
                        new BigDecimal("34990.00"),
                        new BigDecimal("28990.00")));
        assertEquals(
                0,
                PriceCalculator.discountPercent(
                        new BigDecimal("32990.00"),
                        null));
    }

    @Test
    void validatesNineNinetyEndings() {
        assertTrue(PriceCalculator.endsIn990(new BigDecimal("27990.00")));
        assertTrue(PriceCalculator.endsIn990(new BigDecimal("32990.00")));
        assertFalse(PriceCalculator.endsIn990(new BigDecimal("28000.00")));
    }
}
