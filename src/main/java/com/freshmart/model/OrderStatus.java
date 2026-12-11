package com.freshmart.model;

// order lifecycle status
public enum OrderStatus {
    PLACED("Placed"),
    CONFIRMED("Confirmed"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    // check allowed status change
    public boolean canMoveTo(OrderStatus next) {
        return switch (this) {
            case PLACED -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == OUT_FOR_DELIVERY || next == CANCELLED;
            case OUT_FOR_DELIVERY -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    // check order can still be cancelled
    public boolean isCancellable() {
        return canMoveTo(CANCELLED);
    }

    // status display name
    @Override
    public String toString() {
        return displayName;
    }
}
