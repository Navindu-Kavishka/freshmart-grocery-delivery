package com.freshmart.billing;

import com.freshmart.model.Bill;
import com.freshmart.model.Category;
import com.freshmart.model.OrderLine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BillCalculatorTest {

    private final BillCalculator calculator = new BillCalculator();

    // order line helper
    private static OrderLine line(Category category, String price, int quantity) {
        return new OrderLine("T-" + category.ordinal(), "Test item", category, new BigDecimal(price), quantity);
    }

    // compare money values
    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(new BigDecimal(expected), actual);
    }

    // mixed order below the discount limit
    @Test
    void mixedOrderWithoutDiscountUsesHighestFeeAndLineTax() {
        Bill bill = calculator.calculate(List.of(
                line(Category.VEGETABLES, "450.00", 3),
                line(Category.DAIRY, "520.00", 2)));
        assertMoney("2390.00", bill.productTotal());
        assertMoney("0.00", bill.discount());
        assertMoney("400.00", bill.deliveryFee());
        assertMoney("150.70", bill.tax());
        assertMoney("2940.70", bill.finalAmount());
        assertFalse(bill.hasDiscount());
    }

    // discount per category and tax on the discounted value
    @Test
    void orderAboveLimitGetsCategoryDiscountAndTaxOnDiscountedValue() {
        Bill bill = calculator.calculate(List.of(
                line(Category.VEGETABLES, "450.00", 3),
                line(Category.HOUSEHOLD_ESSENTIALS, "980.00", 10)));
        assertMoney("11150.00", bill.productTotal());
        assertMoney("1047.50", bill.discount());
        assertMoney("500.00", bill.deliveryFee());
        assertMoney("946.13", bill.tax());
        assertMoney("11548.63", bill.finalAmount());
        assertTrue(bill.hasDiscount());
    }

    // exactly 10,000 is not above the limit
    @Test
    void totalOfExactlyTenThousandHasNoDiscount() {
        Bill bill = calculator.calculate(List.of(line(Category.HOUSEHOLD_ESSENTIALS, "1000.00", 10)));
        assertMoney("0.00", bill.discount());
        assertMoney("1000.00", bill.tax());
        assertMoney("11500.00", bill.finalAmount());
    }

    // one cent above the limit gets the discount
    @Test
    void totalJustAboveTenThousandGetsDiscount() {
        Bill bill = calculator.calculate(List.of(
                line(Category.HOUSEHOLD_ESSENTIALS, "1000.00", 10),
                line(Category.HOUSEHOLD_ESSENTIALS, "0.01", 1)));
        assertMoney("10000.01", bill.productTotal());
        assertMoney("1000.00", bill.discount());
        assertMoney("900.00", bill.tax());
        assertMoney("10400.01", bill.finalAmount());
    }

    // delivery fee is not taxed
    @Test
    void deliveryFeeIsNotTaxed() {
        Bill bill = calculator.calculate(List.of(line(Category.FRUITS, "100.00", 1)));
        assertMoney("350.00", bill.deliveryFee());
        assertMoney("5.00", bill.tax());
        assertMoney("455.00", bill.finalAmount());
    }

    // empty order is rejected
    @Test
    void emptyOrderIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(List.of()));
    }
}
