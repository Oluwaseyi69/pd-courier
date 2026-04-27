package com.example.pdcourier.exception;

public class BatteryLowException extends RuntimeException {
    public BatteryLowException(String message) {
        super(message);
    }
}
