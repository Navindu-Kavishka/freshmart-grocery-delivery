package com.freshmart.rules;

import com.freshmart.model.Order;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// delivery date and slot chosen, no same-day delivery
public class DeliveryDateRule implements OrderRule {

    // latest bookable day from today
    public static final int MAX_DAYS_AHEAD = 14;

    private final Clock clock;

    public DeliveryDateRule(Clock clock) {
        this.clock = clock;
    }

    // check delivery date and slot
    @Override
    public List<String> check(Order order) {
        List<String> errors = new ArrayList<>();
        LocalDate date = order.getDeliveryDate();
        LocalDate today = LocalDate.now(clock);
        if (date == null) {
            errors.add("Select a delivery date");
        } else if (!date.isAfter(today)) {
            errors.add("Same-day or past delivery is not allowed; choose tomorrow or later");
        } else if (date.isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            errors.add("Delivery date must be within " + MAX_DAYS_AHEAD + " days");
        }
        if (order.getSlot() == null) {
            errors.add("Select a delivery time slot");
        }
        return errors;
    }
}
