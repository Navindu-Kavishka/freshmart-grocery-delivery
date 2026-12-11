package com.freshmart.rules;

import com.freshmart.model.Order;

import java.util.List;

// order must contain at least one product
public class NotEmptyRule implements OrderRule {

    // check order has products
    @Override
    public List<String> check(Order order) {
        if (order.getLines().isEmpty()) {
            return List.of("Add at least one product to the order");
        }
        return List.of();
    }
}
