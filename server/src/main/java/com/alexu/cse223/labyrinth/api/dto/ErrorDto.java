package com.alexu.cse223.labyrinth.api.dto;

import java.time.Instant;

/**
 * Stub DTO representing a structured error response.
 * To be used once exception handling is wired to controllers.
 */
public class ErrorDto {
    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    /** @return the error timestamp */
    public Instant getTimestamp() {
        return timestamp;
    }

    /** @param timestamp the error timestamp */
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    /** @return the HTTP status code */
    public int getStatus() {
        return status;
    }

    /** @param status the HTTP status code */
    public void setStatus(int status) {
        this.status = status;
    }

    /** @return the HTTP error reason */
    public String getError() {
        return error;
    }

    /** @param error the HTTP error reason */
    public void setError(String error) {
        this.error = error;
    }

    /** @return the error message */
    public String getMessage() {
        return message;
    }

    /** @param message the error message */
    public void setMessage(String message) {
        this.message = message;
    }

    /** @return the request path */
    public String getPath() {
        return path;
    }

    /** @param path the request path */
    public void setPath(String path) {
        this.path = path;
    }
}
