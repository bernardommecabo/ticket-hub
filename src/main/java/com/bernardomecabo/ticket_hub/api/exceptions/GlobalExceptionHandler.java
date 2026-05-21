package com.bernardomecabo.ticket_hub.api.exceptions;

import com.bernardomecabo.ticket_hub.api.DTOs.responses.booking.ErrorResponse;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.NotFoundException;
import com.bernardomecabo.ticket_hub.domain.booking.exceptions.SeatAlreadyReservedException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SeatAlreadyReservedException.class)
    public ResponseEntity<ErrorResponse> handleSeatAlreadyReserved(SeatAlreadyReservedException exception) {
        ErrorResponse response = new ErrorResponse();
        response.setMessage("Duplicated Seat Error");
        response.getDetails().add(exception.getMessage());
        return new ResponseEntity<>(response, HttpStatus.CONFLICT); //409 - Conflict
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException exception) {
        ErrorResponse response = new ErrorResponse();
        response.setMessage("Resource Not Found");
        response.getDetails().add(exception.getMessage());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND); //404 - Not Found
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleSecurityException(SecurityException exception){
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage("Security Error");
        errorResponse.getDetails().add(exception.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED); // 401 - Unauthorized
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException exception) {
        ErrorResponse response = new ErrorResponse();
        response.setMessage("Illegal State");
        response.getDetails().add(exception.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY); // 422 - Unprocessable Entity
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException exception) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage("Validation Error");
        errorResponse.getDetails().addAll(exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST); // 400 - Bad Request
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
        ErrorResponse error = new ErrorResponse();
        error.setMessage("Malformed request body");
        error.getDetails().add("Check that all fields are in the correct format");
        error.getDetails().add(ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST); // 400 - Bad Request
    }
}
