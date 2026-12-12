package com.alexu.cse223.labyrinth.domain.events;

import lombok.Getter;

/**
 * Domain event emitted when the hero loses after running out of lives.
 * Carries the elapsed game duration in milliseconds.
 */
public class Lost extends DomainEvent {

    /** Elapsed game time in milliseconds from session start to loss. */
    @Getter 
    private long elapsedTime;

    /**
     * Creates a Lost event with the game id and elapsed time.
     *
     * @param id          the game session id
     * @param elapsedTime elapsed game time in milliseconds from session start to end
     */
    public Lost(String id, long elapsedTime) {
        super(id);
        this.elapsedTime = elapsedTime;
    }
    
    
    @Override 
    public String getType(){
        return "lost";
    }

    @Override
    public String summary() {
        return String.format(
                "Game[%s]: User Lost. Elapsed time: %d",
                gameId, elapsedTime);
    }
}
