package com.bernardomecabo.ticket_hub.application.commands.booking.records;

import com.bernardomecabo.ticket_hub.api.DTOs.requests.booking.UpdateBookingRequest;

import java.util.UUID;

public record UpdateBookingCommand(
        UUID id,
        UUID eventId,
        UUID customerId,
        UUID seatId
) {
    public UpdateBookingCommand(UpdateBookingRequest request){
        this(UUID.fromString(request.id()),UUID.fromString(request.eventId()),UUID.fromString(request.customerId()),UUID.fromString(request.seatId()));
    }
}
