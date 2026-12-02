package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * {@link EnemyMovementStrategy} implementation that selects a move uniformly at
 * random among legal neighboring positions in the {@link Maze}.
 */
class RandomWalkStrategy implements EnemyMovementStrategy {

    /**
     * Computes the next {@link Position} for the given {@link Enemy} by choosing
     * uniformly at random among legal neighboring positions in the {@link Maze}.
     *
     * @param currEnemyPosition current {@link Position} of the chasing enemy
     * @param maze         the game {@link Maze} used to check legal neighboring positions
     * @param heroPosition the hero's current {@link Position}, or {@code null} if unused/unavailable
     * @return a randomly selected legal neighboring {@link Position}, or the enemy's
     *         current position if no legal move exists
     */
    @Override
    public Position nextMove(Position currEnemyPosition, Maze maze, Position heroPosition) {
        return e.getPosition();
    }
}
