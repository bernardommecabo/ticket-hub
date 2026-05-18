package com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking;

import java.util.UUID;

public record BookingDeletedEvent(
        UUID id,
        UUID eventId,
        UUID customerId
) {}
