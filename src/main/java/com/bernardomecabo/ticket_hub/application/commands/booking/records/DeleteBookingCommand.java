package com.bernardomecabo.ticket_hub.application.commands.booking.records;

import com.bernardomecabo.ticket_hub.api.DTOs.requests.booking.DeleteBookingRequest;

import java.util.UUID;

public record DeleteBookingCommand(
        UUID id,
        UUID eventId,
        UUID customerId
) {
    public DeleteBookingCommand(DeleteBookingRequest request){
        this(UUID.fromString(request.id()),UUID.fromString(request.eventId()),UUID.fromString(request.customerId()));
    }
}
