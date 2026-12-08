package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.Objects;

/** A new gem appeared on a free floor cell at the end of a turn. */
public final class GemSpawned extends Event {

    private final Position position;

    /**
     * Creates the event.
     *
     * @param gameId   the session id
     * @param position the cell the gem appeared on
     */
    public GemSpawned(String gameId, Position position) {
        super(gameId);
        this.position = Objects.requireNonNull(position);
    }

    /**
     * Gives the gem's cell.
     *
     * @return where the gem appeared
     */
    public Position getPosition() { return position; }
    
    
    @Override 
    public String getType(){
        return "gem spawned";
        
    }
}