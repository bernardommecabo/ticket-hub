package com.bernardomecabo.ticket_hub.infrastructure.messaging.consumers;

import com.bernardomecabo.ticket_hub.application.commands.booking.records.ExpirationBookingCommand;
import com.bernardomecabo.ticket_hub.application.commands.booking.handlers.ExpireBookingHandler;
import com.bernardomecabo.ticket_hub.infrastructure.config.RabbitExpirationConfig;
import com.bernardomecabo.ticket_hub.infrastructure.messaging.events.CQRS.booking.BookingExpirationEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BookingExpirationConsumer {
    private final ExpireBookingHandler handler;

    public BookingExpirationConsumer(ExpireBookingHandler handler) {
        this.handler = handler;
    }

    @RabbitListener(queues = RabbitExpirationConfig.EXPIRATION_DLQ)
    public void handleExpiration(BookingExpirationEvent event) {
        handler.ProcessTask(new ExpirationBookingCommand(event.id()));
    }
}
