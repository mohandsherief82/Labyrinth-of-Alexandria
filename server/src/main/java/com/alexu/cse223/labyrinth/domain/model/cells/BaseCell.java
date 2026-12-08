package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Hero;

/**
 * Shared behaviour of all cells: stores the position and, by default, lets both
 * the hero and enemies enter and has no effect on the hero.
 */
public abstract class BaseCell implements Cell {
    private final Position location;

    /**
     * Creates a cell at the given location.
     *
     * @param location the position of the cell in the maze
     */
    public BaseCell(Position location) {
        this.location = location;
    }

    @Override
    public Position getPosition() {
        return location;
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public boolean allowsEnemy() {
        return true;
    }

    @Override
    public void playerEffect(Hero player) {
    }
}
