package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Hero;

/**
 * An unlit shaft. The hero who steps in loses a life and returns to the
 * entrance. Enemies never enter it.
 */
public final class Well extends BaseCell {
    /**
     * Creates a well.
     *
     * @param pos the position of the well
     */
    public Well(Position pos) {
        super(pos);
    }

    @Override
    public boolean allowsEnemy() {
        return false;
    }

    @Override
    public void playerEffect(Hero player) {
        player.loseLife();
    }

    @Override
    public CellType getType() {
        return CellType.WELL;
    }
}
