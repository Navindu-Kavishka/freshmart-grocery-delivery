package com.freshmart.billing;

import com.freshmart.model.Bill;
import com.freshmart.model.OrderLine;
import com.freshmart.util.Money;

import java.math.BigDecimal;
import java.util.List;

// final bill calculation in the 5 steps from the brief
public class BillCalculator {

    // discount only when product total is above this
    public static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("10000");

    // calculate bill for order lines
    public Bill calculate(List<OrderLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product");
        }
        BigDecimal total = productTotal(lines);
        boolean discounted = total.compareTo(DISCOUNT_THRESHOLD) > 0;
        BigDecimal discount = discount(lines, discounted);
        BigDecimal fee = deliveryFee(lines);
        BigDecimal tax = tax(lines, discounted);
        BigDecimal finalAmount = total.subtract(discount).add(fee).add(tax);
        return new Bill(total, discount, fee, tax, Money.round(finalAmount));
    }

    // step 1: product total = sum of unit price x quantity
    private BigDecimal productTotal(List<OrderLine> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            total = total.add(line.lineTotal());
        }
        return Money.round(total);
    }

    // step 2: category discount per line when eligible
    private BigDecimal discount(List<OrderLine> lines, boolean discounted) {
        BigDecimal discount = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            discount = discount.add(lineDiscount(line, discounted));
        }
        return Money.round(discount);
    }

    // step 3: one delivery fee, the highest among the order's categories
    private BigDecimal deliveryFee(List<OrderLine> lines) {
        BigDecimal fee = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            fee = fee.max(line.getCategory().getDeliveryFee());
        }
        return Money.round(fee);
    }

    // step 4: category tax on each discounted line value
    private BigDecimal tax(List<OrderLine> lines, boolean discounted) {
        BigDecimal tax = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            BigDecimal taxable = line.lineTotal().subtract(lineDiscount(line, discounted));
            tax = tax.add(Money.round(taxable.multiply(line.getCategory().getTaxRate())));
        }
        return Money.round(tax);
    }

    // discount for one line, rounded
    private BigDecimal lineDiscount(OrderLine line, boolean discounted) {
        if (!discounted) {
            return BigDecimal.ZERO;
        }
        return Money.round(line.lineTotal().multiply(line.getCategory().getDiscountRate()));
    }
}
