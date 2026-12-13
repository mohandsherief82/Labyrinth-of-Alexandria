package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import lombok.Getter;

/**
 * Represents an enemy that uses a strategy to choose its next position.
 */
public class Enemy {

    @Getter
    private Position position;
    private final EnemyMovementStrategy strategy;

    /**
     * Creates an enemy at the given position with the given movement strategy.
     *
     * @param pos   the initial position
     * @param strat the movement strategy
     */
    public Enemy(Position pos, EnemyMovementStrategy strat) {
        this.position = pos;
        this.strategy = strat;
    }

    /**
     * Asks the strategy to choose the next position.
     * Does not move the enemy.
     *
     * @param maze         the maze reader for walkability checks
     * @param heroPosition the hero's current position
     * @return the chosen next position
     */
    public Position nextMove(MazeReader maze, Position heroPosition) {
        return strategy.nextMove(position, maze, heroPosition);
    }

    /**
     * Applies a move approved by the game engine.
     *
     * @param nextPosition the new position
     */
    public void move(Position nextPosition) {
        this.position = nextPosition;
    }

    /**
     * Restores the enemy to its original position.
     *
     * @param position the original position
     */
    public void reset(Position position) {
        this.position = position;
    }
}
