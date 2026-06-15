package com.bernardomecabo.ticket_hub.application.commands.booking.handlers;

import com.bernardomecabo.ticket_hub.application.commands.booking.records.DeleteBookingCommand;
import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.NotFoundException;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.postgre.repositories.booking.BookingRepository;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteBookingHandler {

    private final BookingRepository repository;
    private final StreamBridge streamBridge;

    public DeleteBookingHandler(BookingRepository repository, StreamBridge streamBridge) {
        this.repository = repository;
        this.streamBridge = streamBridge;
    }

    public ResponseEntity<?> ProcessTask(DeleteBookingCommand command){
        Booking exists = repository.findById(command.id())
                .orElseThrow(() -> new NotFoundException("Booking with id " + command.id() + " was not found"));

        if (exists.getEventId().equals(command.eventId()) && exists.getCustomerId().equals(command.customerId())){

            repository.delete(exists);
            streamBridge.send("deleteBookingSync-out-0", exists);
            return new ResponseEntity<>(HttpStatus.OK);
        }else {
            throw new SecurityException("This booking do not belong to this customer or event.");
        }
    }
}
