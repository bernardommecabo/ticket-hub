package com.bernardomecabo.ticket_hub.api.controllers.command;

import com.bernardomecabo.ticket_hub.api.DTOs.requests.booking.*;
import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.CancelBookingResponse;
import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.ConfirmBookingResponse;
import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.CreateBookingResponse;
import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.UpdateBookingResponse;
import com.bernardomecabo.ticket_hub.application.commands.booking.*;
import com.bernardomecabo.ticket_hub.application.commands.booking.handlers.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/v1/bookings")
@Tag(name = "Booking")
public class BookingCommandController {

    private final CreateBookingHandler createBookingHandler;
    private final DeleteBookingHandler deleteBookingHandler;
    private final UpdateBookingHandler updateBookingHandler;
    private final ConfirmBookingHandler confirmBookingHandler;
    private final CancelBookingHandler cancelBookingHandler;

    public BookingCommandController(CreateBookingHandler createBookingHandler, DeleteBookingHandler deleteBookingHandler, UpdateBookingHandler updateBookingHandler, ConfirmBookingHandler confirmBookingHandler, CancelBookingHandler cancelBookingHandler) {
        this.createBookingHandler = createBookingHandler;
        this.deleteBookingHandler = deleteBookingHandler;
        this.updateBookingHandler = updateBookingHandler;
        this.confirmBookingHandler = confirmBookingHandler;
        this.cancelBookingHandler = cancelBookingHandler;
    }

    @PostMapping
    @Operation(summary = "Create a Booking")
    public ResponseEntity<CreateBookingResponse> createBooking(@RequestBody @Valid CreateBookingRequest request){
        CreateBookingCommand command = new CreateBookingCommand(request);
        CreateBookingResponse bookingResponse = createBookingHandler.ProcessTask(command);
        return new ResponseEntity<>(bookingResponse, HttpStatus.CREATED);
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirm a Booking")
    public ResponseEntity<ConfirmBookingResponse> confirmBooking(@RequestBody @Valid ConfirmBookingRequest request){
        ConfirmBookingCommand command = new ConfirmBookingCommand(request);
        ConfirmBookingResponse response = confirmBookingHandler.ProcessTask(command);
        return new ResponseEntity<>(response,HttpStatus.ACCEPTED);
    }

    @PostMapping("/cancel")
    @Operation(summary = "Cancel a Booking")
    public ResponseEntity<CancelBookingResponse> cancelBooking(@RequestBody @Valid CancelBookingRequest request){
        CancelBookingCommand command = new CancelBookingCommand(request);
        CancelBookingResponse response = cancelBookingHandler.ProcessTask(command);
        return new ResponseEntity<>(response, HttpStatus.ACCEPTED);
    }

    @PutMapping
    @Operation(summary = "Update a Booking", description = "Change the seat")
    public ResponseEntity<UpdateBookingResponse> updateBooking(@RequestBody @Valid UpdateBookingRequest request){
        UpdateBookingCommand command = new UpdateBookingCommand(request);
        UpdateBookingResponse bookingResponse = updateBookingHandler.ProcessTask(command);
        return new ResponseEntity<>(bookingResponse, HttpStatus.ACCEPTED);
    }

    @DeleteMapping
    @Operation(summary = "Delete a Booking")
    public ResponseEntity<?> deleteBooking(@RequestBody @Valid DeleteBookingRequest request){
        DeleteBookingCommand command = new DeleteBookingCommand(request);
        return deleteBookingHandler.ProcessTask(command);
    }
}
