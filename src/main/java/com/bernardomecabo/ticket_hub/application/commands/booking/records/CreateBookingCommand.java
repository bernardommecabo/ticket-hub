package com.bernardomecabo.ticket_hub.application.commands.booking.records;

import com.bernardomecabo.ticket_hub.api.DTOs.requests.booking.CreateBookingRequest;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateBookingCommand(
        UUID eventId,
        UUID customerId,
        UUID seatId,
        BigDecimal price
) {
    public CreateBookingCommand(CreateBookingRequest request){
        this(UUID.fromString(request.eventId()),UUID.fromString(request.customerId()),UUID.fromString(request.seatId()),request.price());
    }
}
