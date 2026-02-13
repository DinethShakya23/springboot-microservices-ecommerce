package com.ecommerce.shared.enums;

public enum UserRole {
    CUSTOMER("Customer - Can place and track orders"),
    ADMIN("Admin - Can manage orders and inventory");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
