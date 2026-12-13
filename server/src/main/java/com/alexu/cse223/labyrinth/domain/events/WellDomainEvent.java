package com.alexu.cse223.labyrinth.domain.events;

/**
 * Domain event emitted when the hero steps onto a well cell and loses a life.
 */
public class WellDomainEvent extends DomainEvent {

    /**
     * Creates a WellDomainEvent.
     *
     * @param id the game session ID
     */
    public WellDomainEvent(String id) {
        super(id);
    }

    @Override
    public String getType(){
        return "well";
    }

    @Override
    public String summary() {
        return String.format("Game[%s], User fell in well", gameId);
    }
}
