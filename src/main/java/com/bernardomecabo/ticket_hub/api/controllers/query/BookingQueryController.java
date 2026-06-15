package com.bernardomecabo.ticket_hub.api.controllers.query;

import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.BookingListResponse;
import com.bernardomecabo.ticket_hub.application.queries.booking.handlers.GetBookingsByCustomerIdHandler;
import com.bernardomecabo.ticket_hub.application.queries.booking.records.GetBookingsByCustomerIdQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/bookings")
@Tag(name = "Booking")
public class BookingQueryController {

    private final GetBookingsByCustomerIdHandler handler;

    public BookingQueryController(GetBookingsByCustomerIdHandler handler) {
        this.handler = handler;
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get all bookings by customer ID")
    public ResponseEntity<List<BookingListResponse>> getBookingsByCustomerId(@PathVariable UUID customerId){
        return ResponseEntity.ok(handler.ProcessTask(new GetBookingsByCustomerIdQuery(customerId)));
    }

}
