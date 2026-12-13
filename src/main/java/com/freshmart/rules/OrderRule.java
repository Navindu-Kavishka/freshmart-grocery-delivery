package com.freshmart.rules;

import com.freshmart.model.Order;

import java.util.List;

// one business rule checked before an order is placed
public interface OrderRule {

    // check order, return broken-rule messages
    List<String> check(Order order);
}
