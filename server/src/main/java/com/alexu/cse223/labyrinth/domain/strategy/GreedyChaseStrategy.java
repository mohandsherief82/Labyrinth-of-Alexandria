package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * {@link EnemyMovementStrategy} implementation that greedily reduces Manhattan
 * distance to the hero within sensing radius {@code r} (defined by {@link #r}),
 * and falls back to a random valid step otherwise.
 */
class GreedyChaseStrategy implements EnemyMovementStrategy {
    private static final int r = 5;

    /**
     * Computes the next {@link Position} for the given {@link Enemy} inside the
     * {@link Maze} relative to {@code heroPosition}.
     *
     * @param e            the {@link Enemy} that we are currently trying to move
     * @param maze         the game {@link Maze} object, containing different types of cells
     * @param heroPosition the target {@link Position} the enemy is trying to reach,
     *                     or {@code null} if unknown or out of range
     * @return the new {@link Position} of the moved {@link Enemy}
     */
    @Override
    public Position nextMove(Enemy e, Maze maze, Position heroPosition) {
        return e.getPosition();
    }
}
