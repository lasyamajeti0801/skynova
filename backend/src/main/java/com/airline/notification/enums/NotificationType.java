package com.airline.notification.enums;

public enum NotificationType {
    FLIGHT_DELAY("Flight schedule delay notification"),
    GATE_CHANGE("Gate change operational alert"),
    BOARDING_CALL("Flight boarding group call"),
    BAGGAGE_UPDATE("Baggage milestone tracking event"),
    BOOKING_CONFIRMATION("Booking reservation confirmation"),
    PAYMENT_SUCCESS("Payment receipt and invoice alert"),
    SECURITY_ALERT("Airport security / compliance announcement");

    private final String description;

    NotificationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
