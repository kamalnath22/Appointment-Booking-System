package com.appointment.exception;

// Thrown when a requested resource (user/slot/appointment) doesn't exist
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
