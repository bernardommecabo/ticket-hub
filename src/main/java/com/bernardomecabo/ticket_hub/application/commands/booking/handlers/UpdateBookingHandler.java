package com.bernardomecabo.ticket_hub.application.commands.booking.handlers;

import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.UpdateBookingResponse;
import com.bernardomecabo.ticket_hub.application.commands.booking.records.UpdateBookingCommand;
import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.NotFoundException;
import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingUpdatedEvent;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.postgre.repositories.booking.BookingRepository;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateBookingHandler {

    private final BookingRepository repository;
    private final StreamBridge streamBridge;

    public UpdateBookingHandler(BookingRepository repository, StreamBridge streamBridge) {
        this.repository = repository;
        this.streamBridge = streamBridge;
    }

    public UpdateBookingResponse ProcessTask(UpdateBookingCommand command){
        Booking booking = repository.findById(command.id())
                .orElseThrow(() -> new NotFoundException("Booking with id " + command.id() + " was not found."));

        if (booking.getEventId().equals(command.eventId()) && booking.getCustomerId().equals(command.customerId())){
            booking.setSeatId(command.seatId());

            repository.save(booking);
            streamBridge.send("updateBookingSync-out-0", new BookingUpdatedEvent(booking));
            return new UpdateBookingResponse(booking);
        }else {
            throw new SecurityException("This booking do not belong to this customer or event.");
        }
    }
}
