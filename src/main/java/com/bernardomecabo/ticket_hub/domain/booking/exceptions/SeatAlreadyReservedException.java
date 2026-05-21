package com.bernardomecabo.ticket_hub.domain.booking.exceptions;

import java.util.UUID;

public class SeatAlreadyReservedException extends RuntimeException {
    public SeatAlreadyReservedException(UUID eventId, UUID seatId) {
        super("Seat '"+ seatId +"' is already reserved for event " + eventId);
    }
}
