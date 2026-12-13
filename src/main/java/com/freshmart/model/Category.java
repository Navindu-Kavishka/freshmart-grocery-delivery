package com.freshmart.model;

import java.math.BigDecimal;

// product categories with delivery fee, minimum order, discount and tax rates
public enum Category {
    VEGETABLES("Vegetables", "300", "2000", "0.05", "0.05"),
    FRUITS("Fruits", "350", "2500", "0.05", "0.05"),
    DAIRY("Dairy", "400", "3000", "0.08", "0.08"),
    HOUSEHOLD_ESSENTIALS("Household Essentials", "500", "4000", "0.10", "0.10");

    private final String displayName;
    private final BigDecimal deliveryFee;
    private final BigDecimal minimumOrder;
    private final BigDecimal discountRate;
    private final BigDecimal taxRate;

    // set category rates
    Category(String displayName, String deliveryFee, String minimumOrder,
             String discountRate, String taxRate) {
        this.displayName = displayName;
        this.deliveryFee = new BigDecimal(deliveryFee);
        this.minimumOrder = new BigDecimal(minimumOrder);
        this.discountRate = new BigDecimal(discountRate);
        this.taxRate = new BigDecimal(taxRate);
    }

    // category rate getters
    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public BigDecimal getMinimumOrder() {
        return minimumOrder;
    }

    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    // category display name
    @Override
    public String toString() {
        return displayName;
    }
}
