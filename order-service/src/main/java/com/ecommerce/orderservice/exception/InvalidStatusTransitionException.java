package com.ecommerce.orderservice.exception;

import lombok.Getter;

@Getter
public class InvalidStatusTransitionException extends RuntimeException {

    private final String fromStatus;
    private final String toStatus;
    private final String errorCode;

    public InvalidStatusTransitionException(String fromStatus, String toStatus) {
        super(String.format("Invalid status transition from %s to %s", fromStatus, toStatus));
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.errorCode = "INVALID_STATUS_TRANSITION";
    }
}
