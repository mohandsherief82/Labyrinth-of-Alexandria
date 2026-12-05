package com.alexu.cse223.labyrinth.domain.model.cells;
import com.alexu.cse223.labyrinth.domain.model.Position;
/** The cell where the hero starts and returns to after losing a life. */
final class Entrance extends BaseCell {

    /**
     * Creates the entrance.
     *
     * @param pos the position of the entrance
     */
    Entrance(Position pos) { super(pos); }

    @Override public String getType() { return "ENTRANCE"; }
}