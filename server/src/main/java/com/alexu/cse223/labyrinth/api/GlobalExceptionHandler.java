package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.ErrorDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;

/**
 * Stub global exception handler for structured error responses.
 * All methods are placeholders returning not-implemented responses.
 * To be wired with proper exception mapping once controllers call domain logic.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDto> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorDto error = new ErrorDto();
        error.setTimestamp(Instant.now());
        error.setStatus(400);
        error.setError("Bad Request");
        error.setMessage(ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorDto> handleIllegalState(IllegalStateException ex) {
        ErrorDto error = new ErrorDto();
        error.setTimestamp(Instant.now());
        error.setStatus(409);
        error.setError("Conflict");
        error.setMessage(ex.getMessage());
        return ResponseEntity.status(409).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleGeneric(Exception ex) {
        ErrorDto error = new ErrorDto();
        error.setTimestamp(Instant.now());
        error.setStatus(500);
        error.setError("Internal Server Error");
        error.setMessage(ex.getMessage());
        return ResponseEntity.internalServerError().body(error);
    }
}
