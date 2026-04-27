package com.example.pdcourier.exception;

public class InvalidBoxStateException extends RuntimeException {
    public InvalidBoxStateException(String message) {
        super(message);
    }
}
