package com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking;

import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.BookingStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingStatusChangedEvent(
        UUID id,
        BookingStatus status,
        LocalDateTime lastUpdated)
{
    public BookingStatusChangedEvent(Booking booking){
        this(booking.getId(),booking.getStatus(), LocalDateTime.now());
    }
}
