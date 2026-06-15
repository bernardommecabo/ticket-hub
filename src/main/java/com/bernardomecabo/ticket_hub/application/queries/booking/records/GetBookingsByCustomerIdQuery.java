package com.bernardomecabo.ticket_hub.application.queries.booking.records;

import java.util.UUID;

public record GetBookingsByCustomerIdQuery(UUID customerId) {
}
