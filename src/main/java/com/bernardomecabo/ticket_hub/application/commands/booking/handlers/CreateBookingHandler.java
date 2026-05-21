package com.bernardomecabo.ticket_hub.application.commands.booking.handlers;

import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.CreateBookingResponse;
import com.bernardomecabo.ticket_hub.application.commands.booking.CreateBookingCommand;
import com.bernardomecabo.ticket_hub.domain.booking.Booking;
import com.bernardomecabo.ticket_hub.domain.booking.BookingStatus;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.SeatAlreadyReservedException;
import com.bernardomecabo.ticket_hub.infrastructure.config.RabbitExpirationConfig;
import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingCreatedEvent;
import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingExpirationEvent;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.postgre.repositories.booking.BookingRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CreateBookingHandler {

    private final BookingRepository repository;
    private final StreamBridge streamBridge;
    private final RabbitTemplate rabbitTemplate;

    public CreateBookingHandler(BookingRepository repository, StreamBridge streamBridge, RabbitTemplate rabbitTemplate){
        this.repository = repository;
        this.streamBridge = streamBridge;
        this.rabbitTemplate = rabbitTemplate;
    }

    public CreateBookingResponse ProcessTask(CreateBookingCommand command){
        Booking booking = Booking.reserve(command);

        boolean seatTaken = repository.existsByEventIdAndSeatIdAndStatusIn(
                command.eventId(),
                command.seatId(),
                List.of(BookingStatus.PENDING,BookingStatus.CONFIRMED)
        );
        if (seatTaken){throw new SeatAlreadyReservedException(command.eventId(),command.seatId());
        }

        repository.save(booking);
        streamBridge.send("createBookingSync-out-0", new BookingCreatedEvent(booking));
        rabbitTemplate.convertAndSend("", RabbitExpirationConfig.EXPIRATION_QUEUE, new BookingExpirationEvent(booking.getId()));
        return new CreateBookingResponse(booking);
    }
}
