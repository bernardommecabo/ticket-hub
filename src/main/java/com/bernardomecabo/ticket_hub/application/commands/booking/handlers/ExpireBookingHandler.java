package com.bernardomecabo.ticket_hub.application.commands.booking.handlers;

import com.bernardomecabo.ticket_hub.application.commands.booking.ExpirationBookingCommand;
import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.BookingStatus;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.NotFoundException;
import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingExpiredEvent;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.postgre.repositories.booking.BookingRepository;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class ExpireBookingHandler {
    private final BookingRepository repository;
    private final StreamBridge streamBridge;

    public ExpireBookingHandler(BookingRepository repository, StreamBridge streamBridge) {
        this.repository = repository;
        this.streamBridge = streamBridge;
    }

    public void ProcessTask(ExpirationBookingCommand command){
        Optional<Booking> exists = repository.findById(command.id());
        if (exists.isPresent()) {
            Booking booking = exists.get();
            if (booking.getStatus() != BookingStatus.PENDING) return;

            booking.expire();

            repository.save(booking);
            streamBridge.send("bookingExpiredSync-out-0", new BookingExpiredEvent(booking.getId()));
        }
        else throw new NotFoundException("Booking with id " + command.id() + " not found to be expired");
    }
}
