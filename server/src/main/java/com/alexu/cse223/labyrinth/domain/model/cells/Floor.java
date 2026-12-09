package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Position;

/** An open cell with no effect of its own. */
public final class Floor extends BaseCell {

    /**
     * Creates a floor cell.
     *
     * @param pos the position of the floor cell
     */
    public Floor(Position pos) {
        super(pos);
    }

    @Override
    public CellType getType() {
        return CellType.FLOOR;
    }
}
