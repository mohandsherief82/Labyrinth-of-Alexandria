package com.alexu.cse223.labyrinth.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Presentation DTO representing a domain event emitted during a turn.
 *
 * <p>{@code elapsedTime} is populated only for {@code Won} and {@code Lost} events
 * (in milliseconds) and omitted from JSON for all other event types.</p>
 *
 * @param type        the event type name (e.g. {@code Moved}, {@code Won}, {@code Lost})
 * @param elapsedTime elapsed game time in milliseconds, present only on {@code Won} and {@code Lost} events
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GameEventDto(
        String type,
        Long elapsedTime
) {
    /**
     * Creates a {@link GameEventDto} without an elapsed-time payload.
     *
     * @param type the event type name
     */
    public GameEventDto(String type) {
        this(type, null);
    }
}
