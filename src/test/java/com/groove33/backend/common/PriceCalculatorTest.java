package com.groove33.backend.common;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
