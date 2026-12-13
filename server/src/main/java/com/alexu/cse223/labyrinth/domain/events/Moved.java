package com.alexu.cse223.labyrinth.domain.events;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Domain event emitted when the hero moves from one cell to another.
 * Contains the new position the hero moved to.
 */
public class Moved extends DomainEvent {
    private Position movPos;

    /**
     * Creates a Moved event.
     *
     * @param id  the game session ID
     * @param pos the new position
     */
    public Moved(String id,Position pos) {
        super(id);
        this.movPos = pos;
    }

    public String getType(){
        return "moved to position " + movPos.toString();
    }

    @Override
    public String summary() {
        return String.format(
                "Game[%s]: User moved to position ",
                gameId) + movPos.toString();
    }
}
