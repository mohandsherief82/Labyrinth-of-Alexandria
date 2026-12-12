package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Hero;

/**
 * A way out of the labyrinth. Reaching it causes the game engine
 * to mark the session as won.
 */
public final class Exit extends BaseCell {

    /**
     * Creates an exit.
     *
     * @param pos the position of the exit
     */
    public Exit(Position pos) {
        super(pos);
    }

    @Override
    public void playerEffect(Hero player) {
    }

    @Override
    public CellType getType() {
        return CellType.EXIT;
    }
}
