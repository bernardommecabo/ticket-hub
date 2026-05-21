package com.bernardomecabo.ticket_hub.api.exceptions;

import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.ErrorResponse;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.SeatAlreadyReservedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SeatAlreadyReservedException.class)
    public ResponseEntity<ErrorResponse> handleSeatAlreadyReserved(SeatAlreadyReservedException exception) {
        return new ResponseEntity<>(new ErrorResponse(exception.getMessage()), HttpStatus.CONFLICT); //409 - Conflict
    }
}
