package com.bernardomecabo.ticket_hub.domain;

import com.bernardomecabo.ticket_hub.application.commands.booking.records.CreateBookingCommand;
import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.BookingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;

public class BookingTest {

    private Booking booking;

    @BeforeEach
    void setUp() {
        CreateBookingCommand command = new CreateBookingCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("99.90")
        );
        booking = Booking.reserve(command);
    }

    // happy path
    @Test
    void shouldCreateBookingWithPendingStatus(){
        assertNotNull(booking.getId());
        assertNotNull(booking.getEventId());
        assertNotNull(booking.getCustomerId());
        assertNotNull(booking.getSeatId());
        assertNotNull(booking.getCreatedAt());
        assertEquals(new BigDecimal("99.90"), booking.getPrice());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }

    @Test
    void shouldConfirmPendingBooking(){
        booking.confirm();
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    void shouldCancelPendingBooking(){
        booking.cancel();
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    void shouldExpirePendingBooking(){
        booking.expire();
        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
    }


    // bad path
    @Test
    void shouldThrowWhenConfirmingConfirmedBooking(){
        booking.confirm();

        assertThrows(IllegalStateException.class,booking::confirm);
    }

    @Test
    void shouldThrowWhenCancelingConfirmedBooking(){
        booking.confirm();

        assertThrows(IllegalStateException.class,booking::cancel);
    }

    @Test
    void shouldThrowWhenExpiringConfirmedBooking(){
        booking.confirm();

        assertThrows(IllegalStateException.class,booking::expire);
    }

    @Test
    void shouldThrowWhenConfirmingExpiredBooking(){
        booking.expire();

        assertThrows(IllegalStateException.class,booking::confirm);
    }

    @Test
    void shouldThrowWhenCancelingExpiredBooking(){
        booking.expire();

        assertThrows(IllegalStateException.class,booking::cancel);
    }

    @Test
    void shouldThrowWhenConfirmingCancelledBooking(){
        booking.cancel();

        assertThrows(IllegalStateException.class,booking::confirm);
    }
}
