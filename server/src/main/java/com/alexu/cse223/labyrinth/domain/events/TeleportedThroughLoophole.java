package com.alexu.cse223.labyrinth.domain.events;

/**
 * Domain event emitted when the hero steps on a loophole cell and is teleported
 * to its paired loophole position.
 */
public class TeleportedThroughLoophole extends DomainEvent {

    /**
     * Creates a TeleportedThroughLoophole event.
     *
     * @param id the game session ID
     */
    public TeleportedThroughLoophole(String id) {
        super(id);
    }

    @Override
    public String getType(){
        return "loophole";
    }

    @Override
    public String summary() {
        return String.format("Game[%s]: User teleported through a loophole", gameId);
    }
}
