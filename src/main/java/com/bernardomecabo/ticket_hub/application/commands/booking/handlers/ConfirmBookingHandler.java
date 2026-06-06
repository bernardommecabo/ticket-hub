package com.bernardomecabo.ticket_hub.application.commands.booking.handlers;

import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.ConfirmBookingResponse;
import com.bernardomecabo.ticket_hub.application.commands.booking.ConfirmBookingCommand;
import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.NotFoundException;
import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingStatusChangedEvent;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.postgre.repositories.booking.BookingRepository;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ConfirmBookingHandler {

    private final BookingRepository repository;
    private final StreamBridge  streamBridge;

    public ConfirmBookingHandler(BookingRepository repository, StreamBridge streamBridge) {
        this.repository = repository;
        this.streamBridge = streamBridge;
    }

    public ConfirmBookingResponse ProcessTask(ConfirmBookingCommand command){
        Booking booking = repository.findById(command.id())
                .orElseThrow(() -> new NotFoundException("Booking with id " + command.id() + " was not found."));

        if (booking.getEventId().equals(command.eventId()) && booking.getCustomerId().equals(command.customerId())){
            booking.confirm();

            repository.save(booking);
            streamBridge.send("syncBookingStatus-out-0", new BookingStatusChangedEvent(booking));
            return new ConfirmBookingResponse(booking, "Booking confirmed successfully to the event " + command.eventId() + ".");
        }else {
            throw new SecurityException("This booking do not belong to this customer or event.");
        }
    }
}
