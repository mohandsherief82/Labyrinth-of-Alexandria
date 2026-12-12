package com.alexu.cse223.labyrinth.domain.events;

public class GemCollected extends DomainEvent {

    /**
     * Creates the event.
     *
     * @param id the game session id
     */
    public GemCollected(String id) {
        super(id);
    }
    
    @Override 
    public String getType(){
        return "gem collected";
    }

}
