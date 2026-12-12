package com.freshmart.ui;

import com.freshmart.model.OrderLine;
import com.freshmart.model.Product;
import com.freshmart.service.ProductCatalog;
import com.freshmart.validation.ValidationException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// products and quantities picked by the customer
public class ShoppingCart {

    private final Map<String, Integer> items = new LinkedHashMap<>();

    // add quantity of an In Stock product
    public void add(Product product, int quantity) {
        if (!product.isOrderable()) {
            throw new ValidationException(product.getName() + " is " + product.getStockStatus()
                    + " and cannot be added to the cart");
        }
        int total = items.getOrDefault(product.getId(), 0) + quantity;
        checkStock(product, total);
        items.put(product.getId(), total);
    }

    // change quantity of a cart item
    public void setQuantity(Product product, int quantity) {
        checkStock(product, quantity);
        items.put(product.getId(), quantity);
    }

    // remove item
    public void remove(String productId) {
        items.remove(productId);
    }

    // empty cart
    public void clear() {
        items.clear();
    }

    // check cart is empty
    public boolean isEmpty() {
        return items.isEmpty();
    }

    // total number of units
    public int itemCount() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }

    // cart items as order lines with current prices
    public List<OrderLine> lines(ProductCatalog catalog) {
        List<OrderLine> lines = new ArrayList<>();
        items.forEach((id, quantity) -> catalog.findById(id)
                .ifPresent(product -> lines.add(OrderLine.of(product, quantity))));
        return lines;
    }

    // quantity must be 1 to stock on hand
    private void checkStock(Product product, int quantity) {
        if (quantity < 1) {
            throw new ValidationException("Quantity must be at least 1");
        }
        if (quantity > product.getQuantity()) {
            throw new ValidationException("Only " + product.getQuantity() + " of " + product.getName() + " in stock");
        }
    }
}
