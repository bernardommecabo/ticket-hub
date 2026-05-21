package com.bernardomecabo.ticket_hub.domain.booking.exceptions;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
