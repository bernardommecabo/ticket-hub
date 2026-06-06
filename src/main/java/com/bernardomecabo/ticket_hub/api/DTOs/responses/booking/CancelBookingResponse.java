package com.bernardomecabo.ticket_hub.api.DTOs.responses.booking;

import com.bernardomecabo.ticket_hub.domain.booking.Booking;

import java.util.UUID;

public record CancelBookingResponse(
        UUID id,
        String message
) {
    public  CancelBookingResponse(Booking booking, String message) {
        this(booking.getId(), message);
    }
}
