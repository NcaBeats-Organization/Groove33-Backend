package com.groove33.backend.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);
    private static final BigDecimal NINE_NINETY = BigDecimal.valueOf(990);

    private PriceCalculator() {
    }

    public static BigDecimal finalPrice(BigDecimal price, BigDecimal salePrice) {
        if (price == null) return BigDecimal.ZERO;
        if (salePrice != null
                && salePrice.signum() > 0
                && salePrice.compareTo(price) < 0) {
            return salePrice.setScale(2, RoundingMode.HALF_UP);
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    public static int discountPercent(BigDecimal price, BigDecimal salePrice) {
        if (price == null
                || price.signum() <= 0
                || salePrice == null
                || salePrice.signum() <= 0
                || salePrice.compareTo(price) >= 0) {
            return 0;
        }

        BigDecimal ratio = salePrice.divide(price, 6, RoundingMode.HALF_UP);
        BigDecimal discount = BigDecimal.ONE.subtract(ratio).multiply(HUNDRED);
        return discount.setScale(0, RoundingMode.FLOOR).intValue();
    }

    public static boolean endsIn990(BigDecimal value) {
        return value != null
                && value.remainder(THOUSAND).compareTo(NINE_NINETY) == 0;
    }
}
