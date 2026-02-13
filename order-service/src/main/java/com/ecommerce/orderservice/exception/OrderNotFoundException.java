package com.ecommerce.orderservice.exception;

import lombok.Getter;

@Getter
public class OrderNotFoundException extends RuntimeException {

    private final Long orderId;
    private final String errorCode;

    public OrderNotFoundException(Long orderId) {
        super("Order not found with id: " + orderId);
        this.orderId = orderId;
        this.errorCode = "ORDER_NOT_FOUND";
    }

    public OrderNotFoundException(String orderNumber) {
        super("Order not found with order number: " + orderNumber);
        this.orderId = null;
        this.errorCode = "ORDER_NOT_FOUND";
    }
}
