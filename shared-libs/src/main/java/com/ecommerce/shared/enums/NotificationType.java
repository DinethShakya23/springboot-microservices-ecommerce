package com.ecommerce.shared.enums;

public enum NotificationType {
    ORDER_CREATED("Order placed successfully"),
    ORDER_PROCESSING("Order is being processed"),
    ORDER_READY("Order ready for pickup"),
    ORDER_COMPLETED("Order completed"),
    ORDER_REJECTED("Order rejected"),
    WELCOME("Welcome notification"),
    PASSWORD_RESET("Password reset notification");

    private final String description;

    NotificationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
