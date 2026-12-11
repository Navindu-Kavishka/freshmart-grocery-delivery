package com.freshmart.model;

import java.math.BigDecimal;

// final bill amounts for an order
public record Bill(BigDecimal productTotal,
                   BigDecimal discount,
                   BigDecimal deliveryFee,
                   BigDecimal tax,
                   BigDecimal finalAmount) {

    // check discount applied
    public boolean hasDiscount() {
        return discount.signum() > 0;
    }
}
