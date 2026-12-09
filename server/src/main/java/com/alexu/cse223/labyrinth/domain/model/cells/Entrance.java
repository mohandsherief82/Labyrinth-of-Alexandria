package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Position;

/** The cell where the hero starts and returns to after losing a life. */
public final class Entrance extends BaseCell {

    /**
     * Creates the entrance.
     *
     * @param pos the position of the entrance
     */
    public Entrance(Position pos) {
        super(pos);
    }

    @Override
    public CellType getType() {
        return CellType.ENTRANCE;
    }
}
