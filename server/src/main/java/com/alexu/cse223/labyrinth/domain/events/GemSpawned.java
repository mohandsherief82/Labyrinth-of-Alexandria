package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;
import lombok.Getter;

import java.util.Objects;

/** A new gem appeared on a free floor cell at the end of a turn. */
@Getter
public final class GemSpawned extends DomainEvent {

    /**
     * -- GETTER --
     *  Gives the gem's cell.
     *
     * @return where the gem appeared
     */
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

    @Override
    public String getType(){
        return "gem spawned";
    }

    @Override
    public String summary() {
        return String.format(
                "Game[%s]: New gem spawned at ",
                gameId) + position.toString();
    }
}
