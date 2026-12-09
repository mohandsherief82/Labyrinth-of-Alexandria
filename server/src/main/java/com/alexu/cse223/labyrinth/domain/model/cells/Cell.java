package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Hero;

/**
 * One square of the labyrinth grid. A cell knows where it is, who may enter it
 * and what happens to the hero who arrives on it.
 *
 * <p>The cell types are wall, floor, entrance, exit, well and loophole.
 * Code outside this package works with them only through this interface.</p>
 */
public interface Cell {

    /**
     * Tells whether the hero may move onto this cell. A walkable cell is not
     * necessarily safe: a well is walkable but costs a life.
     *
     * @return {@code true} if the hero may enter, {@code false} if a move here
     *         must be rejected
     */
    default boolean isWalkable() { return true; }

    /**
     * Tells whether an enemy may move onto this cell.
     *
     * @return {@code true} if enemies may enter; {@code false} for walls, wells
     *         and loopholes
     */
    default boolean allowsEnemy() { return true; }

    /**
     * Gives the location of this cell in the maze.
     *
     * @return the position of this cell
     */
    Position getPosition();

    /**
     * Gives the type of this cell, for describing the maze to clients.
     *
     * @return one of {@link CellType#WALL}, {@link CellType#FLOOR},
     *         {@link CellType#ENTRANCE}, {@link CellType#EXIT},
     *         {@link CellType#WELL} or {@link CellType#LOOPHOLE}
     */
    CellType getType();

    /**
     * Applies this cell's effect to a hero who has just moved onto it. The
     * caller must first check {@link #isWalkable()} and move the hero here.
     * Many cells have no effect.
     *
     * @param player the hero who arrived; must not be {@code null}
     */
    default void playerEffect(Hero player) {}
}
