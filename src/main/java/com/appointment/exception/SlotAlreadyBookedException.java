package com.appointment.exception;

// Thrown when the atomic update returns 0 rows — slot was already taken
public class SlotAlreadyBookedException extends RuntimeException {
    public SlotAlreadyBookedException(String message) {
        super(message);
    }
}
