package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.model.cells.Cell;

/**
 * The explorer controlled by the player. The hero starts at the entrance with
 * 3 lives and can hold at most 5.
 */
public interface Hero {

    /**
     * Tells whether the hero can keep playing.
     *
     * @return {@code true} if at least one life remains, {@code false} otherwise
     */
    public boolean isAlive();

    /**
     * Adds one life. Has no effect if the hero already has the maximum of 5.
     */
    public void gainLife();

    /**
     * Removes one life, never going below zero, and returns the hero to the
     * entrance.
     */
    public void loseLife();

    /**
     * Moves the hero onto an adjacent cell as an ordinary step. This does not
     * apply the cell's effect; the caller applies it afterwards.
     *
     * @param newpos the destination cell; the caller must ensure that it is
     *               adjacent to the hero and walkable
     *               it should also use the cell to apply its effect
     */
    public void move(Cell newpos);

    /**
     * Places the hero directly at a position, which need not be adjacent. The
     * effect of the destination cell is not applied, so arriving through a
     * loophole does not trigger its partner.
     *
     * @param pos the destination position
     */
    public void teleport(Position pos);
}