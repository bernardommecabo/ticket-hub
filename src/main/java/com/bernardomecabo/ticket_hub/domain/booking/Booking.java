package com.bernardomecabo.ticket_hub.domain.booking;

import com.bernardomecabo.ticket_hub.application.commands.booking.records.CreateBookingCommand;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "booking")
public class Booking {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID eventId;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private UUID seatId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private LocalDateTime createdAt;

    protected Booking() {}

    public static Booking reserve(CreateBookingCommand command){
        Booking booking = new Booking();
        booking.id = UUID.randomUUID();
        booking.eventId = command.eventId();
        booking.customerId = command.customerId();
        booking.seatId = command.seatId();
        booking.price = command.price(); // !! todo: learn safer ways
        booking.status = BookingStatus.PENDING;
        booking.createdAt = LocalDateTime.now();
        return booking;
    }

    public void confirm(){
        if (this.status != BookingStatus.PENDING){
            throw new IllegalStateException("Only pending bookings can be confirmed!");
        }
        this.status = BookingStatus.CONFIRMED;
    }

    public void cancel(){
        if (this.status != BookingStatus.PENDING){
            throw new IllegalStateException("Only pending bookings can be cancelled!");
        }
        this.status = BookingStatus.CANCELLED;
    }

    public void expire(){
        if (this.status != BookingStatus.PENDING){
            throw new IllegalStateException("Only pending bookings can be expired!");
        }
        this.status = BookingStatus.EXPIRED;
    }
}
