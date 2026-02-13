package com.ecommerce.shared.enums;

public enum OrderStatus {
    PENDING("Order placed, waiting for admin approval"),
    PROCESSING("Order accepted by admin, being prepared"),
    READY_TO_CLAIM("Order prepared, ready for customer pickup"),
    COMPLETED("Order picked up by customer"),
    REJECTED("Order rejected or cancelled");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canTransitionTo(OrderStatus newStatus) {
        switch (this) {
            case PENDING:
                return newStatus == PROCESSING || newStatus == REJECTED;
            case PROCESSING:
                return newStatus == READY_TO_CLAIM || newStatus == REJECTED;
            case READY_TO_CLAIM:
                return newStatus == COMPLETED || newStatus == REJECTED;
            case COMPLETED:
            case REJECTED:
                return false;
            default:
                return false;
        }
    }
}
