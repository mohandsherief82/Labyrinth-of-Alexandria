package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.ErrorDto;
import jakarta.servlet.http.HttpServletRequest;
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
     * (e.g., invalid direction, unknown level, invalid maze dimensions, or
     * unwalkable/out-of-bounds move).
     *
     * @param ex      the exception
     * @param request the current HTTP request
     * @return HTTP 400 with error details
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDto> handleIllegalArgumentException(IllegalArgumentException ex,
                                                                   HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * Handles {@link NullPointerException} thrown when required arguments are missing.
     *
     * @param ex      the exception
     * @param request the current HTTP request
     * @return HTTP 400 with error details
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorDto> handleNullPointerException(NullPointerException ex,
                                                               HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * Handles {@link IllegalStateException} thrown when an operation conflicts with
     * current game/maze state (e.g., moving after a game has already ended).
     *
     * @param ex      the exception
     * @param request the current HTTP request
     * @return HTTP 409 with error details
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorDto> handleIllegalStateException(IllegalStateException ex,
                                                                HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    /**
     * Handles any other unexpected exceptions.
     *
     * @param ex      the exception
     * @param request the current HTTP request
     * @return HTTP 500 with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleGenericException(Exception ex,
                                                           HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request);
    }

    private ResponseEntity<ErrorDto> buildErrorResponse(HttpStatus status,
                                                        String message,
                                                        HttpServletRequest request) {
        ErrorDto error = new ErrorDto();
        error.setTimestamp(Instant.now());
        error.setStatus(status.value());
        error.setError(status.getReasonPhrase());
        error.setMessage(message);
        error.setPath(request != null ? request.getRequestURI() : null);
        return ResponseEntity.status(status).body(error);
    }
}
