package com.freshmart.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockAndStatusTest {

    // status boundaries around 0 and the low-stock limit
    @ParameterizedTest
    @CsvSource({"0, OUT_OF_STOCK", "1, LOW_STOCK", "10, LOW_STOCK", "11, IN_STOCK"})
    void stockStatusFollowsQuantity(int quantity, StockStatus expected) {
        assertEquals(expected, StockStatus.fromQuantity(quantity));
    }

    // only In Stock can be ordered
    @Test
    void onlyInStockIsOrderable() {
        assertTrue(StockStatus.IN_STOCK.isOrderable());
        assertFalse(StockStatus.LOW_STOCK.isOrderable());
        assertFalse(StockStatus.OUT_OF_STOCK.isOrderable());
    }

    // status updates as stock moves
    @Test
    void productStatusChangesWithStock() {
        Product product = new Product("veg001", "Carrot 1kg", Category.VEGETABLES, new BigDecimal("450.00"), 11);
        assertEquals("VEG001", product.getId());
        product.reduceStock(1);
        assertEquals(StockStatus.LOW_STOCK, product.getStockStatus());
        product.reduceStock(10);
        assertEquals(StockStatus.OUT_OF_STOCK, product.getStockStatus());
        product.restoreStock(11);
        assertEquals(StockStatus.IN_STOCK, product.getStockStatus());
    }

    // cannot take more than is in stock
    @Test
    void reducingBelowZeroIsRejected() {
        Product product = new Product("VEG001", "Carrot 1kg", Category.VEGETABLES, new BigDecimal("450.00"), 2);
        assertThrows(IllegalArgumentException.class, () -> product.reduceStock(3));
        assertEquals(2, product.getQuantity());
    }

    // allowed status path
    @Test
    void orderMovesThroughDeliveryStatuses() {
        Order order = new Order("C1", List.of(), LocalDate.of(2026, 12, 13), DeliverySlot.MORNING);
        order.moveTo(OrderStatus.CONFIRMED);
        order.moveTo(OrderStatus.OUT_FOR_DELIVERY);
        order.moveTo(OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    // skipping a status is not allowed
    @Test
    void skippingStatusIsRejected() {
        Order order = new Order("C1", List.of(), LocalDate.of(2026, 12, 13), DeliverySlot.MORNING);
        assertThrows(IllegalStateException.class, () -> order.moveTo(OrderStatus.DELIVERED));
        assertEquals(OrderStatus.PLACED, order.getStatus());
    }

    // cancel only from Placed or Confirmed
    @Test
    void cancelOnlyBeforeDispatch() {
        assertTrue(OrderStatus.PLACED.isCancellable());
        assertTrue(OrderStatus.CONFIRMED.isCancellable());
        assertFalse(OrderStatus.OUT_FOR_DELIVERY.isCancellable());
        assertFalse(OrderStatus.DELIVERED.isCancellable());
        assertFalse(OrderStatus.CANCELLED.isCancellable());
        Order order = new Order("C1", List.of(), LocalDate.of(2026, 12, 13), DeliverySlot.MORNING);
        order.moveTo(OrderStatus.CONFIRMED);
        order.moveTo(OrderStatus.OUT_FOR_DELIVERY);
        assertThrows(IllegalStateException.class, order::cancel);
    }
}
