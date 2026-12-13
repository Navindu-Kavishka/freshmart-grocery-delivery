package com.freshmart.rules;

import com.freshmart.model.Order;
import com.freshmart.model.OrderLine;
import com.freshmart.util.Money;

import java.math.BigDecimal;
import java.util.List;

// product total must reach the highest category minimum in the order
public class MinimumOrderRule implements OrderRule {

    // check minimum order value
    @Override
    public List<String> check(Order order) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal minimum = BigDecimal.ZERO;
        for (OrderLine line : order.getLines()) {
            total = total.add(line.lineTotal());
            minimum = minimum.max(line.getCategory().getMinimumOrder());
        }
        if (total.compareTo(minimum) < 0) {
            return List.of("Minimum order is " + Money.format(minimum)
                    + "; add " + Money.format(minimum.subtract(total)) + " more");
        }
        return List.of();
    }
}
