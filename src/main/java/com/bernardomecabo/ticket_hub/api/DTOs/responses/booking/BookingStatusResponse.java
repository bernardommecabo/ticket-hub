package com.bernardomecabo.ticket_hub.api.DTOs.responses.booking;

import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.BookingStatus;

import java.util.UUID;

public record BookingStatusResponse(
        UUID id,
        BookingStatus status
) {
    public BookingStatusResponse(Booking booking){
        this(booking.getId(),booking.getStatus());
    }
}
