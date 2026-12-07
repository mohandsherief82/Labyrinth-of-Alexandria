package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.model.cells.Cell;
import com.alexu.cse223.labyrinth.domain.model.cells.Exit;

/**
 * The explorer controlled by the player. The hero starts at the entrance with
 * 3 lives and can hold at most 5. It tracks lives, collected gems and position,
 * and holds no maze knowledge: the engine decides which moves are legal.
 */
public interface Hero {

    /**
     * Tells whether the hero can keep playing.
     *
     * @return {@code true} if at least one life remains, {@code false} otherwise
     */
    boolean isAlive();

    /**
     * Counts one collected gem and adds one life. The life is not added if the
     * hero already has the maximum of 5, but the gem still counts for the score.
     */
    void gainLife();

    /**
     * Removes one life, never going below zero, and returns the hero to the
     * entrance.
     */
    void loseLife();

    /**
     * Moves the hero onto a cell and applies that cell's effect. The effect may
     * move the hero again, for example back to the entrance after a well or to
     * the partner of a loophole. The caller must first check that the cell is
     * adjacent and walkable.
     *
     * @param cell the destination cell; must not be {@code null}
     * @throws NullPointerException if the cell is {@code null}
     */
    void move(Cell cell);

    /**
     * Places the hero directly at a position, which need not be adjacent. The
     * effect of the destination cell is not applied, so arriving through a
     * loophole does not trigger its partner.
     *
     * @param pos the destination position; must not be {@code null}
     * @throws NullPointerException if the position is {@code null}
     */
    void teleport(Position pos);

    /**
     * Gives the hero's current position.
     *
     * @return the position, which is the entrance after a life is lost
     */
    Position getPosition();

    /**
     * Gives the number of lives remaining.
     *
     * @return the lives, from 0 to 5
     */
    int getLives();

    /**
     * Gives the number of gems collected so far.
     *
     * @return the gem count, for the score and HUD
     */
    int getGems();
    
      /**
     * set winning to true called by exit cells{@link Exit}
     *
     * @return the position, which is the entrance after a life is lost
     */
    void setWin();
}