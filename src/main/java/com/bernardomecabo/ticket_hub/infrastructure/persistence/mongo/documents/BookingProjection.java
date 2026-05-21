package com.bernardomecabo.ticket_hub.infrastructure.persistence.mongo.documents;

import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingCreatedEvent;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Document(collection = "bookings")
public class BookingProjection{
    @Id
    private UUID id;

    private UUID eventId;
    private UUID customerId;
    private UUID seatId;
    private String status;
    private BigDecimal price;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;

    //Necessary for mongo expiration sync
    @PersistenceCreator
    public BookingProjection(){}

    public BookingProjection(BookingCreatedEvent event) {
        this.id = event.id();
        this.eventId = event.eventId();
        this.customerId = event.customerId();
        this.seatId = event.seatId();
        this.status = event.status();
        this.price = event.price();
        this.createdAt = event.createdAt();
        this.lastUpdated = event.lastUpdated();
    }
}
