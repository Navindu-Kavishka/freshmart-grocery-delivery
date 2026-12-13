package com.freshmart.model;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

// product record
public class Product {

    private final String id;
    private String name;
    private Category category;
    private BigDecimal unitPrice;
    private int quantity;

    // create product, ID stored in upper case
    public Product(String id, String name, Category category, BigDecimal unitPrice, int quantity) {
        this.id = Objects.requireNonNull(id, "id").trim().toUpperCase(Locale.ROOT);
        setName(name);
        setCategory(category);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
    }

    // product getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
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

    // current stock status
    public StockStatus getStockStatus() {
        return StockStatus.fromQuantity(quantity);
    }

    // check product can be ordered
    public boolean isOrderable() {
        return getStockStatus().isOrderable();
    }

    // update name
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    // update category
    public void setCategory(Category category) {
        this.category = Objects.requireNonNull(category, "category");
    }

    // validate and update unit price
    public void setUnitPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than 0");
        }
        this.unitPrice = price;
    }

    // validate and update quantity
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
    }

    // reduce stock for placed order
    public void reduceStock(int amount) {
        if (amount <= 0 || amount > quantity) {
            throw new IllegalArgumentException("Not enough stock for " + name);
        }
        quantity -= amount;
    }

    // restore stock for cancelled order
    public void restoreStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        quantity += amount;
    }

    // compare products by ID
    @Override
    public boolean equals(Object other) {
        return other instanceof Product product && id.equals(product.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    // product label
    @Override
    public String toString() {
        return id + " - " + name;
    }
}
