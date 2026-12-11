package com.freshmart.model;

import java.math.BigDecimal;
import java.util.Objects;

// one product row in an order, copied at order time
public class OrderLine {

    private final String productId;
    private final String productName;
    private final Category category;
    private final BigDecimal unitPrice;
    private final int quantity;

    // create order line
    public OrderLine(String productId, String productName, Category category,
                     BigDecimal unitPrice, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        this.productId = Objects.requireNonNull(productId, "productId");
        this.productName = Objects.requireNonNull(productName, "productName");
        this.category = Objects.requireNonNull(category, "category");
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice");
        this.quantity = quantity;
    }

    // order line from a product
    public static OrderLine of(Product product, int quantity) {
        return new OrderLine(product.getId(), product.getName(), product.getCategory(),
                product.getUnitPrice(), quantity);
    }

    // line total: unit price x quantity
    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // order line getters
    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}
