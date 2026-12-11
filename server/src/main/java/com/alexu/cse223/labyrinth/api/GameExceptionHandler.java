package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;

/**
 * Global exception handler for REST API errors. Converts unhandled exceptions
 * into structured {@link ErrorDto} responses with proper HTTP status codes.
 */
@ControllerAdvice
public class GameExceptionHandler {

    /**
     * Handles {@link IllegalArgumentException} thrown by the facade or controller
     * (e.g., invalid direction, unknown level, invalid maze dimensions).
     *
     * @param ex the exception
     * @return HTTP 400 with error details
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDto> handleIllegalArgumentException(IllegalArgumentException ex) {
        ErrorDto error = new ErrorDto();
        error.setTimestamp(Instant.now());
        error.setStatus(HttpStatus.BAD_REQUEST.value());
        error.setError("Bad Request");
        error.setMessage(ex.getMessage());
        error.setPath(null);
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Handles {@link NullPointerException} thrown when required arguments are missing.
     *
     * @param ex the exception
     * @return HTTP 400 with error details
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorDto> handleNullPointerException(NullPointerException ex) {
        ErrorDto error = new ErrorDto();
        error.setTimestamp(Instant.now());
        error.setStatus(HttpStatus.BAD_REQUEST.value());
        error.setError("Bad Request");
        error.setMessage(ex.getMessage());
        error.setPath(null);
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Handles any other unexpected exceptions.
     *
     * @param ex the exception
     * @return HTTP 500 with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleGenericException(Exception ex) {
        ErrorDto error = new ErrorDto();
        error.setTimestamp(Instant.now());
        error.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.setError("Internal Server Error");
        error.setMessage(ex.getMessage());
        error.setPath(null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
