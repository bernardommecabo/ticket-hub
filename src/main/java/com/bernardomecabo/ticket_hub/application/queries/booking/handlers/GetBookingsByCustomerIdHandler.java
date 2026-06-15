package com.bernardomecabo.ticket_hub.application.queries.booking.handlers;

import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.BookingListResponse;
import com.bernardomecabo.ticket_hub.application.queries.booking.records.GetBookingsByCustomerIdQuery;
import com.bernardomecabo.ticket_hub.infrastructure.persistence.mongo.repositories.MongoBookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GetBookingsByCustomerIdHandler {

    private final MongoBookingRepository mongoRepository;

    public GetBookingsByCustomerIdHandler(MongoBookingRepository mongoRepository) {
        this.mongoRepository = mongoRepository;
    }

    public List<BookingListResponse> ProcessTask(GetBookingsByCustomerIdQuery query){
        return mongoRepository.findByCustomerId(query.customerId())
                .stream()
                .map(BookingListResponse::new)
                .toList();
    }
}
