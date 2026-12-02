package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Defines a movement strategy for determining an {@link Enemy}'s next
 * {@link Position} within a {@link Maze}.
 */
public interface EnemyMovementStrategy {

    int[][] CARDINAL_DIRECTIONS = {
            {-1, 0}, // west
            {1, 0},  // east
            {0, 1},  // north
            {0, -1}  // south
    };

    /**
     * Calculates the next candidate position for the given enemy on its turn.
     *
     * @param currEnemyPosition current {@link Position} of the chasing enemy
     * @param maze         the maze providing grid bounds and obstacle/walkability state
     * @param heroPosition the hero's current position
     * @return the chosen next {@link Position} for the enemy
     */
    Position nextMove(Position currEnemyPosition, Maze maze, Position heroPosition);
}
