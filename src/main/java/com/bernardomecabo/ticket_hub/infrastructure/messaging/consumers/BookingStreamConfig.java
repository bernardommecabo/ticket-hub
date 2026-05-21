package com.bernardomecabo.ticket_hub.infrastructure.messaging.consumers;

import com.bernardomecabo.ticket_hub.domain.booking.BookingStatus;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.NotFoundException;
import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.*;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.mongo.documents.BookingProjection;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.mongo.repositories.MongoBookingRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class BookingStreamConfig {

    @Bean
    public Consumer<BookingCreatedEvent> createBookingSync(MongoBookingRepository repository) {
        return event -> {
            BookingProjection projection = new BookingProjection(event);
            repository.save(projection);
        };
    }

    @Bean
    public Consumer<BookingUpdatedEvent> updateBookingSync (MongoBookingRepository repository){
        return event -> {
            BookingProjection projection = repository.findById(event.id());
            if(projection != null){
                projection.setSeatId(event.seatId());
                projection.setLastUpdated(event.lastUpdated());
                repository.save(projection);
            }
            else{
                throw new NotFoundException("The projection of the booking with id:" + event.id() + " was not found");
            }
        };
    }

    @Bean
    public Consumer<BookingDeletedEvent> deleteBookingSync(MongoBookingRepository repository) {
        return event -> {
            BookingProjection projection = repository.findById(event.id());
            if(projection != null){
                repository.delete(projection);
            }
            else{
                throw new NotFoundException("The projection of the booking with id:" + event.id() + " was not found");
            }
        };
    }

    @Bean
    public Consumer<BookingExpiredEvent> bookingExpiredSync(MongoBookingRepository repository) {
        return event -> {
            BookingProjection projection = repository.findById(event.id());
            if(projection != null){
                projection.setStatus(BookingStatus.EXPIRED.toString());
                repository.save(projection);
            }else {
                throw new NotFoundException("The projection of the booking with id:" + event.id() + " was not found");
            }
        };
    }
}
