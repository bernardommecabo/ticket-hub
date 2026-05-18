package com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking;

import com.bernardomecabo.ticket_hub.domain.booking.Booking;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingUpdatedEvent(
        UUID id,
        UUID eventId,
        UUID customerId,
        String seatId,
        LocalDateTime lastUpdated
) {
    public BookingUpdatedEvent(Booking booking){
        this(booking.getId(), booking.getEventId(), booking.getCustomerId(), booking.getSeatId(),LocalDateTime.now());
    }
}
