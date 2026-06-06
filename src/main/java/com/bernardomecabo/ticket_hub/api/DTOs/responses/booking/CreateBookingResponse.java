package com.bernardomecabo.ticket_hub.api.DTOs.responses.booking;

import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreateBookingResponse(
        UUID id,
        UUID eventId,
        UUID customerId,
        UUID seatId,
        BigDecimal price,
        BookingStatus status,
        LocalDateTime createdAt
) {
    public CreateBookingResponse(Booking booking) {
        this(booking.getId(),booking.getEventId(),booking.getCustomerId(), booking.getSeatId(), booking.getPrice(),booking.getStatus(),booking.getCreatedAt());
    }
}
