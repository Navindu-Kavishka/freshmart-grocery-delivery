package com.freshmart.rules;

import com.freshmart.model.Category;
import com.freshmart.model.DeliverySlot;
import com.freshmart.model.Order;
import com.freshmart.model.OrderLine;
import com.freshmart.model.Product;
import com.freshmart.service.ProductCatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderRulesTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-12T03:00:00Z"), ZoneId.of("Asia/Colombo"));
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 12);

    private ProductCatalog catalog;
    private Product carrot;
    private Product leeks;
    private Product pumpkin;

    // catalog with in-stock, low-stock and out-of-stock products
    @BeforeEach
    void setUp() {
        catalog = new ProductCatalog();
        carrot = new Product("VEG001", "Carrot 1kg", Category.VEGETABLES, new BigDecimal("450.00"), 20);
        leeks = new Product("VEG003", "Leeks 500g", Category.VEGETABLES, new BigDecimal("320.00"), 8);
        pumpkin = new Product("VEG004", "Pumpkin 1kg", Category.VEGETABLES, new BigDecimal("220.00"), 0);
        catalog.add(carrot);
        catalog.add(leeks);
        catalog.add(pumpkin);
    }

    // order helper with tomorrow morning delivery
    private static Order order(OrderLine... lines) {
        return new Order("C1", List.of(lines), TODAY.plusDays(1), DeliverySlot.MORNING);
    }

    // order helper with chosen date and slot
    private static Order deliveryOn(LocalDate date, DeliverySlot slot) {
        return new Order("C1", List.of(), date, slot);
    }

    // empty order
    @Test
    void emptyOrderIsRejected() {
        assertEquals(List.of("Add at least one product to the order"), new NotEmptyRule().check(order()));
    }

    // order with products
    @Test
    void orderWithProductsPassesNotEmptyRule() {
        assertTrue(new NotEmptyRule().check(order(OrderLine.of(carrot, 1))).isEmpty());
    }

    // in stock with enough quantity
    @Test
    void inStockProductWithEnoughQuantityPasses() {
        assertTrue(new AllInStockRule(catalog).check(order(OrderLine.of(carrot, 20))).isEmpty());
    }

    // low and out of stock are blocked
    @Test
    void lowAndOutOfStockProductsAreBlocked() {
        List<String> errors = new AllInStockRule(catalog).check(order(OrderLine.of(leeks, 1), OrderLine.of(pumpkin, 1)));
        assertEquals(List.of(
                "Leeks 500g is Low Stock; only In Stock items can be ordered",
                "Pumpkin 1kg is Out of Stock; only In Stock items can be ordered"), errors);
    }

    // more than available stock
    @Test
    void quantityAboveStockIsBlocked() {
        List<String> errors = new AllInStockRule(catalog).check(order(OrderLine.of(carrot, 21)));
        assertEquals(List.of("Only 20 of Carrot 1kg left"), errors);
    }

    // removed product
    @Test
    void removedProductIsBlocked() {
        OrderLine line = OrderLine.of(carrot, 1);
        catalog.remove("VEG001");
        assertEquals(List.of("Carrot 1kg is no longer available"), new AllInStockRule(catalog).check(order(line)));
    }

    // below category minimum shows the shortfall
    @Test
    void totalBelowMinimumShowsShortfall() {
        List<String> errors = new MinimumOrderRule().check(order(OrderLine.of(carrot, 3)));
        assertEquals(List.of("Minimum order is LKR 2,000.00; add LKR 650.00 more"), errors);
    }

    // exactly the minimum passes
    @Test
    void totalEqualToMinimumPasses() {
        OrderLine line = new OrderLine("VEG009", "Test", Category.VEGETABLES, new BigDecimal("500.00"), 4);
        assertTrue(new MinimumOrderRule().check(order(line)).isEmpty());
    }

    // mixed categories use the highest minimum
    @Test
    void mixedOrderUsesHighestCategoryMinimum() {
        OrderLine soap = new OrderLine("HOU001", "Soap", Category.HOUSEHOLD_ESSENTIALS, new BigDecimal("500.00"), 3);
        List<String> errors = new MinimumOrderRule().check(order(OrderLine.of(carrot, 3), soap));
        assertEquals(List.of("Minimum order is LKR 4,000.00; add LKR 1,150.00 more"), errors);
    }

    // same-day delivery
    @Test
    void sameDayDeliveryIsRejected() {
        List<String> errors = new DeliveryDateRule(CLOCK).check(deliveryOn(TODAY, DeliverySlot.EVENING));
        assertEquals(List.of("Same-day or past delivery is not allowed; choose tomorrow or later"), errors);
    }

    // tomorrow and the last allowed day
    @Test
    void tomorrowAndLastAllowedDayAreAccepted() {
        DeliveryDateRule rule = new DeliveryDateRule(CLOCK);
        assertTrue(rule.check(deliveryOn(TODAY.plusDays(1), DeliverySlot.MORNING)).isEmpty());
        assertTrue(rule.check(deliveryOn(TODAY.plusDays(DeliveryDateRule.MAX_DAYS_AHEAD), DeliverySlot.MORNING)).isEmpty());
    }

    // too far ahead
    @Test
    void dateBeyondMaxDaysIsRejected() {
        List<String> errors = new DeliveryDateRule(CLOCK)
                .check(deliveryOn(TODAY.plusDays(DeliveryDateRule.MAX_DAYS_AHEAD + 1), DeliverySlot.MORNING));
        assertEquals(List.of("Delivery date must be within 14 days"), errors);
    }

    // missing date and slot both reported
    @Test
    void missingDateAndSlotAreBothReported() {
        List<String> errors = new DeliveryDateRule(CLOCK).check(deliveryOn(null, null));
        assertEquals(List.of("Select a delivery date", "Select a delivery time slot"), errors);
    }
}
