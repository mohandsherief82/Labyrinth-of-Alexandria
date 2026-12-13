package com.alexu.cse223.labyrinth.domain.events;

import lombok.Getter;

/**
 * Domain event emitted when something happens in the game.
 * Every event carries the ID of the game session it belongs to,
 * enabling observers (such as the HUD projector) to filter events
 * by game.
 */
@Getter
public abstract class DomainEvent {
    /**
     * -- GETTER --
     *  Returns the game session id this event belongs to.
     *
     * @return the game session id
     */
    String gameId;

    /**
     * Creates a domain event associated with the given game session.
     *
     * @param id the game session identifier; must not be {@code null}
     */
    public DomainEvent(String id){
        this.gameId =id;
    }

    /**
     * Returns the type of this event as a short descriptive string.
     *
     * @return a string describing the event type (e.g., "moved", "gem collected", "won", "lost")
     */
    public String getType() {
        return "event";
    }

    /**
     * Returns a short human-readable summary of this event.
     *
     * @return event summary string
     */
    public String summary() {
        return null;
    }

}
