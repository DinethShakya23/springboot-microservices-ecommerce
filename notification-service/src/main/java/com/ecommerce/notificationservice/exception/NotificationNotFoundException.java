package com.ecommerce.notificationservice.exception;

public class NotificationNotFoundException extends RuntimeException {

    private final String errorCode;

    public NotificationNotFoundException(String message) {
        super(message);
        this.errorCode = "NOTIFICATION_NOT_FOUND";
    }

    public NotificationNotFoundException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
