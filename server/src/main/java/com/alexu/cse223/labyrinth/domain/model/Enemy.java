package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import lombok.Getter;

/**
 * Represents an enemy in the labyrinth that determines and applies its next
 * {@link Position} using an assigned {@link EnemyMovementStrategy}.
 */
public class Enemy {
    @Getter
    private Position position;
    private final EnemyMovementStrategy strategy;

    public Enemy(Position pos, EnemyMovementStrategy strat) {
        this.position = pos;
        this.strategy = strat;
    }

    /**
     * Returns the enemy's current {@link Position} in the {@link MazeReader}.
     *
     * @return the current {@link Position} of this {@link Enemy}
     */
    public Position getPosition() {
        return this.position;
    }

    /**
     * Updates this enemy's {@link Position} by delegating move selection to its
     * current {@link EnemyMovementStrategy}.
     *
     * @param maze         the game {@link MazeReader} in which the enemy moves
     * @param heroPosition the hero's current {@link Position}, or {@code null} if unavailable
     */
    public void move(MazeReader maze, Position heroPosition) {
        this.position = this.strategy.nextMove(this.position, maze, heroPosition);
    }
}
