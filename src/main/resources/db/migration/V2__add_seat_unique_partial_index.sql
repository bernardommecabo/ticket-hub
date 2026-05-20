CREATE UNIQUE INDEX uk_booking_event_seat_active
    ON booking (event_id, seat_id)
    WHERE status IN ('PENDING', 'CONFIRMED');
