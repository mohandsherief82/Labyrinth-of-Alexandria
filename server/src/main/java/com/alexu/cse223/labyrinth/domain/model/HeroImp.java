package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.model.cells.Cell;
import com.alexu.cse223.labyrinth.domain.model.cells.Exit;
import lombok.Getter;

import java.util.Objects;

/**
 * The standard hero. It tracks lives, collected gems and position. It starts on the
 * entrance, loses lives to enemies and wells, and gains them from gems up to a cap of 5.
 * It holds no maze knowledge, so the engine decides which moves are legal.
 */
public class HeroImp implements Hero {

    /** Lives the hero starts with when none are specified. */
    public static final int DEFAULT_LIVES = 3;

    /** The most lives the hero can hold at once. */
    public static final int MAX_LIVES = 5;

    private final Position initialPosition;
    /**
     * -- GETTER --
     *  Gives the number of lives remaining.
     *
     * @return the lives, from 0 to {@link #MAX_LIVES}
     */
    @Getter
    private int lives;
    /**
     * -- GETTER --
     *  Gives the number of gems collected so far.
     *
     * @return the gem count, for the score and HUD
     */
    @Getter
    private int gems;
    private Position pos;
    private boolean win;

    /**
     * Creates a hero with a chosen number of starting lives.
     *
     * @param lives the starting lives, from 1 to {@link #MAX_LIVES}
     * @param pos   the entrance position, where the hero starts and returns to
     * @throws IllegalArgumentException if the lives are outside that range
     * @throws NullPointerException     if the position is null
     */
    public HeroImp(int lives, Position pos) {
        if (lives < 1 || lives > MAX_LIVES) {
            throw new IllegalArgumentException("Lives must be between 1 and " + MAX_LIVES);
        }

        this.pos = Objects.requireNonNull(pos);
        this.initialPosition = pos;
        this.lives = lives;

        win = false;
    }

    /**
     * Creates a hero with the default 3 lives.
     *
     * @param pos the entrance position, where the hero starts and returns to
     * @throws NullPointerException if the position is null
     */
    public HeroImp(Position pos) {
        this(DEFAULT_LIVES, pos);
    }

    /**
     * Counts one collected gem and adds a life, never going above {@link #MAX_LIVES}.
     * The gem still counts for the score when the hero is already at the cap.
     */
    @Override
    public void gainLife() {
        gems++;

        lives = Math.min(MAX_LIVES, lives + 1);
    }

    /**
     * Tells whether the hero can keep playing.
     *
     * @return {@code true} if at least one life remains
     */
    @Override
    public boolean isAlive() {
        return lives > 0;
    }

    /**
     * Removes one life, never going below zero, and returns the hero to the entrance.
     */
    @Override
    public void loseLife() {
        lives = Math.max(lives - 1, 0);

        pos = initialPosition;
    }

    /**
     * Places the hero at a position without applying that cell's effect, so arriving
     * through a loophole cannot trigger the partner loophole again.
     *
     * @param newpos the destination, which must not be null
     * @throws NullPointerException if the destination is null
     */
    @Override
    public void teleport(Position newpos) {
        this.pos = Objects.requireNonNull(newpos);
    }

    /**
     * Moves the hero onto a cell and applies that cell's effect. The caller must
     * already have checked that the cell is adjacent and walkable. The effect may
     * move the hero again, for example back to the entrance after a well.
     *
     * @param cell the destination cell, which must not be null
     * @throws NullPointerException if the cell is null
     */
    @Override
    public void move(Cell cell) {
        Objects.requireNonNull(cell);

        pos = cell.getPosition();

        cell.playerEffect(this);
    }

    /**
     * Gives the hero's current position.
     *
     * @return the position, which is the entrance after a life is lost
     */
    public Position getPosition() {
        return pos;
    }

    /**
     * set winning to true called by exit cells{@link Exit}
     *
     * @return the position, which is the entrance after a life is lost
     */
    public void setWin() {
        // TODO: the hero returning to the winning position shouldn't be here.
        win = true;
    }

    /**
     * checks wining
     *
     * @return winning state
     */
    public boolean getWin(){
        return win;
    }
}
