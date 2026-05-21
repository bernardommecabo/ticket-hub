package com.bernardomecabo.ticket_hub.api.DTOs.requests.booking;

import com.bernardomecabo.ticket_hub.api.exceptions.ValidUUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateBookingRequest(
        @ValidUUID
        String eventId,

        @ValidUUID
        String customerId,

        @ValidUUID
        String seatId,

        @Positive(message = "The Price must be a positive number")
        @NotNull(message = "The Price must not be null")
        BigDecimal price
        ) {}
