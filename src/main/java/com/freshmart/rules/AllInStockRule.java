package com.freshmart.rules;

import com.freshmart.model.Order;
import com.freshmart.model.OrderLine;
import com.freshmart.model.Product;
import com.freshmart.service.ProductCatalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// every product must be In Stock with enough quantity
public class AllInStockRule implements OrderRule {

    private final ProductCatalog catalog;

    public AllInStockRule(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    // check stock for each order line
    @Override
    public List<String> check(Order order) {
        List<String> errors = new ArrayList<>();
        for (OrderLine line : order.getLines()) {
            Optional<Product> product = catalog.findById(line.getProductId());
            if (product.isEmpty()) {
                errors.add(line.getProductName() + " is no longer available");
            } else if (!product.get().isOrderable()) {
                errors.add(line.getProductName() + " is " + product.get().getStockStatus()
                        + "; only In Stock items can be ordered");
            } else if (product.get().getQuantity() < line.getQuantity()) {
                errors.add("Only " + product.get().getQuantity() + " of " + line.getProductName() + " left");
            }
        }
        return errors;
    }
}
