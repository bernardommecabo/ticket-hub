package com.bernardomecabo.ticket_hub.api.DTOs.requests.booking;

import com.bernardomecabo.ticket_hub.api.exceptions.ValidUUID;

public record ConfirmBookingRequest(
        @ValidUUID
        String id,

        @ValidUUID
        String eventId,

        @ValidUUID
        String customerId,

        @ValidUUID
        String seatId) {
}
