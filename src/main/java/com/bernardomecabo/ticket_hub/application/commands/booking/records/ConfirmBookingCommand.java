package com.bernardomecabo.ticket_hub.application.commands.booking.records;

import com.bernardomecabo.ticket_hub.api.DTOs.requests.booking.ConfirmBookingRequest;

import java.util.UUID;

public record ConfirmBookingCommand(
        UUID id,
        UUID eventId,
        UUID customerId,
        UUID seatId
) {
    public ConfirmBookingCommand(ConfirmBookingRequest request){
        this(UUID.fromString(request.id()),UUID.fromString(request.eventId()),UUID.fromString(request.customerId()),UUID.fromString(request.seatId()));
    }
}
