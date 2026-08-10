package com.car.service.core.exception;

public class InvalidEntityStateException extends RuntimeException {
    public InvalidEntityStateException(String message) {
        super(message);
    }
}
