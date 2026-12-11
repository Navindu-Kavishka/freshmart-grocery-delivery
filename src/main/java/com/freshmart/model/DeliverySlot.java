package com.freshmart.model;

import java.time.LocalTime;

// delivery time slots
public enum DeliverySlot {
    MORNING(LocalTime.of(8, 0), LocalTime.of(12, 0)),
    AFTERNOON(LocalTime.of(12, 0), LocalTime.of(16, 0)),
    EVENING(LocalTime.of(16, 0), LocalTime.of(20, 0));

    private final LocalTime start;
    private final LocalTime end;

    DeliverySlot(LocalTime start, LocalTime end) {
        this.start = start;
        this.end = end;
    }

    // slot times
    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    // slot label like "Morning (08:00 - 12:00)"
    public String label() {
        String name = name().charAt(0) + name().substring(1).toLowerCase();
        return name + " (" + start + " - " + end + ")";
    }

    @Override
    public String toString() {
        return label();
    }
}
