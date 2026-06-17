package com.bernardomecabo.ticket_hub.infrastructure.persistence.mongo.documents;

import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingCreatedEvent;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public UUID getSeatId() {
        return seatId;
    }

    public void setSeatId(UUID seatId) {
        this.seatId = seatId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
