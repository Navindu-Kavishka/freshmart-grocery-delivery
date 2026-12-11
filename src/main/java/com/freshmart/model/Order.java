package com.freshmart.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// customer delivery order
public class Order {

    private String id;
    private final String customerId;
    private final List<OrderLine> lines;
    private final LocalDate deliveryDate;
    private final DeliverySlot slot;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private Bill bill;

    // create new order
    public Order(String customerId, List<OrderLine> lines, LocalDate deliveryDate, DeliverySlot slot) {
        this(null, customerId, lines, deliveryDate, slot, OrderStatus.PLACED, LocalDateTime.now(), null);
    }

    // load saved order
    public Order(String id, String customerId, List<OrderLine> lines, LocalDate deliveryDate,
                 DeliverySlot slot, OrderStatus status, LocalDateTime createdAt, Bill bill) {
        this.id = id;
        this.customerId = Objects.requireNonNull(customerId, "customerId");
        this.lines = new ArrayList<>(Objects.requireNonNull(lines, "lines"));
        this.deliveryDate = deliveryDate;
        this.slot = slot;
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.bill = bill;
    }

    // order getters
    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public DeliverySlot getSlot() {
        return slot;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Bill getBill() {
        return bill;
    }

    // set ID after first save
    public void assignId(String id) {
        if (this.id != null) {
            throw new IllegalStateException("Order already has an ID");
        }
        this.id = Objects.requireNonNull(id, "id");
    }

    // attach calculated bill
    public void attachBill(Bill bill) {
        this.bill = Objects.requireNonNull(bill, "bill");
    }

    // move to next status
    public void moveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move order from " + status + " to " + next);
        }
        status = next;
    }

    // cancel order
    public void cancel() {
        if (!status.isCancellable()) {
            throw new IllegalStateException("Order can no longer be cancelled (" + status + ")");
        }
        status = OrderStatus.CANCELLED;
    }
}
