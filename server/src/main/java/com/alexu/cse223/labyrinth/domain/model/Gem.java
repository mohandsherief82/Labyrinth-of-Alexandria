package com.alexu.cse223.labyrinth.domain.model;

/**
 * A gem lying on a cell of the labyrinth. Collecting it gives the hero one
 * extra life, up to the maximum of 5, after which the gem leaves the board.
 * This class only records where the gem is; the game rules apply the reward.
 */
public class Gem {
    private Position location;

    /**
     * Creates a gem at the given position. The position is not validated, so
     * the caller must choose a free floor cell.
     *
     * @param pos where the gem lies
     */
    public Gem(Position pos){
        this.location=pos;
    }

    /**
     * Gives the position of this gem.
     *
     * @return the position where the gem lies
     */
    public Position getPosition(){
        return this.location;
    }
}
