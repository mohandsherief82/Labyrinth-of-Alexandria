package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Position;

/** A solid cell that neither the hero nor enemies can enter. */
public final class Wall extends BaseCell {
    /**
     * Creates a wall.
     *
     * @param pos the position of the wall
     */
    public Wall(Position pos) {
        super(pos);
    }

    @Override
    public boolean isWalkable() {
        return false;
    }

    @Override
    public boolean allowsEnemy() {
        return false;
    }

    @Override
    public CellType getType() {
        return CellType.WALL;
    }
}
