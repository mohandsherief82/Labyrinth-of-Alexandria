package com.alexu.cse223.labyrinth.domain.events;

import lombok.Getter;

/**
 * Domain event emitted when the hero wins by reaching an exit.
 * Carries the elapsed game duration in milliseconds.
 */
public class Won extends Event {

    /** Elapsed game time in milliseconds from session start to win. */
    @Getter 
    private long elapsedTime;

    /**
     * Creates a Won event with the game id and elapsed time.
     *
     * @param id          the game session id
     * @param elapsedTime elapsed game time in milliseconds from session start to end
     */
    public Won(String id, long elapsedTime) {
        super(id);
        this.elapsedTime = elapsedTime;
    }
    
    @Override 
    public String getType(){
        return "won";
    }

}