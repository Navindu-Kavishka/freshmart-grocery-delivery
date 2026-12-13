package com.freshmart.model;

// stock status of a product
public enum StockStatus {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    // low stock limit
    public static final int LOW_STOCK_LIMIT = 10;

    private final String displayName;

    StockStatus(String displayName) {
        this.displayName = displayName;
    }

    // stock status from quantity
    public static StockStatus fromQuantity(int quantity) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        }
        return quantity <= LOW_STOCK_LIMIT ? LOW_STOCK : IN_STOCK;
    }

    // check orderable status
    public boolean isOrderable() {
        return this == IN_STOCK;
    }

    // status display name
    @Override
    public String toString() {
        return displayName;
    }
}
