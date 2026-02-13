package com.ecommerce.cartservice.exception;

public class CartException extends RuntimeException {

    private final String errorCode;

    public CartException(String message) {
        super(message);
        this.errorCode = "CART_ERROR";
    }

    public CartException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
