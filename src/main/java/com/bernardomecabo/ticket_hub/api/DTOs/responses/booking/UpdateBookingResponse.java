package com.bernardomecabo.ticket_hub.api.DTOs.responses.booking;

import com.bernardomecabo.ticket_hub.domain.booking.Booking;

import java.util.UUID;

public record UpdateBookingResponse(
        UUID id,
        UUID seatId
) {
    public UpdateBookingResponse(Booking booking){
        this(booking.getId(),booking.getSeatId());
    }
}
