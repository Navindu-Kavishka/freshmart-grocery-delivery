package com.freshmart.service;

import com.freshmart.AppContext;
import com.freshmart.model.Customer;
import com.freshmart.model.DeliverySlot;
import com.freshmart.model.Order;
import com.freshmart.model.OrderLine;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-12T03:00:00Z"), ZoneId.of("Asia/Colombo"));
    private static final LocalDate TOMORROW = LocalDate.of(2026, 12, 13);

    @TempDir
    Path dir;

    private AppContext context;
    private Customer customer;
    private Product carrot;
    private Product laundry;

    // fresh seeded database with one customer
    @BeforeEach
    void setUp() {
        context = new AppContext(dir.resolve("test.db"), CLOCK);
        customer = context.accounts().register(new Customer(null, "Nimal Perera", "nimal@mail.lk", null,
                "200012345678", "0771234567", "12 Lake Rd, Kandy"), "pass1234".toCharArray());
        carrot = context.catalog().findById("VEG001").orElseThrow();
        laundry = context.catalog().findById("HOU002").orElseThrow();
    }

    // place the sample order with discount
    private Order placeSampleOrder() {
        return context.orders().placeOrder(customer,
                List.of(OrderLine.of(carrot, 3), OrderLine.of(laundry, 10)), TOMORROW, DeliverySlot.EVENING);
    }

    // placing reduces stock and stores the bill
    @Test
    void placingOrderReducesStockAndAttachesBill() {
        int carrotBefore = carrot.getQuantity();
        int laundryBefore = laundry.getQuantity();
        Order order = placeSampleOrder();
        assertNotNull(order.getId());
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(new BigDecimal("11548.63"), order.getBill().finalAmount());
        assertEquals(carrotBefore - 3, carrot.getQuantity());
        assertEquals(laundryBefore - 10, laundry.getQuantity());
        assertEquals(List.of(order), context.orders().historyFor(customer));
    }

    // every broken rule is reported and nothing changes
    @Test
    void brokenRulesAreAllReportedAndStockIsUnchanged() {
        int before = carrot.getQuantity();
        ValidationException error = assertThrows(ValidationException.class, () -> context.orders()
                .placeOrder(customer, List.of(OrderLine.of(carrot, 1)), LocalDate.of(2026, 12, 12), null));
        assertEquals(List.of(
                "Minimum order is LKR 2,000.00; add LKR 1,550.00 more",
                "Same-day or past delivery is not allowed; choose tomorrow or later",
                "Select a delivery time slot"), error.getErrors());
        assertEquals(before, carrot.getQuantity());
        assertEquals(List.of(), context.orders().historyFor(customer));
    }

    // cancelling returns the stock
    @Test
    void cancellingOrderRestoresStock() {
        int before = laundry.getQuantity();
        Order order = placeSampleOrder();
        context.orders().cancel(order);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(before, laundry.getQuantity());
    }

    // cannot cancel once out for delivery
    @Test
    void orderOutForDeliveryCannotBeCancelled() {
        Order order = placeSampleOrder();
        int after = laundry.getQuantity();
        context.orders().advance(order, OrderStatus.CONFIRMED);
        context.orders().advance(order, OrderStatus.OUT_FOR_DELIVERY);
        assertThrows(IllegalStateException.class, () -> context.orders().cancel(order));
        assertEquals(after, laundry.getQuantity());
    }

    // orders, status and stock survive a restart
    @Test
    void ordersAndStockAreSavedToTheDatabase() {
        Order order = placeSampleOrder();
        context.orders().advance(order, OrderStatus.CONFIRMED);
        AppContext reopened = new AppContext(dir.resolve("test.db"), CLOCK);
        Order saved = reopened.orders().allOrders().get(0);
        assertEquals(order.getId(), saved.getId());
        assertEquals(OrderStatus.CONFIRMED, saved.getStatus());
        assertEquals(new BigDecimal("11548.63"), saved.getBill().finalAmount());
        assertEquals(laundry.getQuantity(), reopened.catalog().findById("HOU002").orElseThrow().getQuantity());
    }
}
