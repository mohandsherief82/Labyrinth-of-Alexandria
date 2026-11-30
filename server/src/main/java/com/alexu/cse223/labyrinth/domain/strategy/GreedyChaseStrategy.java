package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * {@link EnemyMovementStrategy} implementation that greedily reduces Manhattan
 * distance to the hero within sensing radius {@code R} (defined by {@link #R}),
 * and falls back to a random valid step otherwise.
 */
class GreedyChaseStrategy implements EnemyMovementStrategy {
    private static final int R = 5;

    /**
     * Computes the next {@link Position} for the given {@link Enemy} inside the
     * {@link Maze} relative to {@code heroPosition}.
     *
     * @param e            the {@link Enemy} that we are currently trying to move
     * @param maze         the game {@link Maze} object, containing different types of cells
     * @param heroPosition the target {@link Position} the enemy is trying to reach,
     *                     or {@code null} if unknown or out of range
     * @return the new {@link Position} of the moved {@link Enemy}, or its current
     *         {@link Position} if no valid move is available
     */
    @Override
    public Position nextMove(Enemy e, Maze maze, Position heroPosition) {
        Position current = e.getPosition();

        if (heroPosition == null) {
            return current;
        }

        if (current.getSquareDistance(heroPosition) > R * R) {
            // Move randomly.
            return null;  // placeholder for now.
        }

        int bestDistance = Integer.MAX_VALUE;
        Position bestPosition = current;

        for (int[] direction : CARDINAL_DIRECTIONS) {
            int nextX = current.getX() + direction[0];
            int nextY = current.getY() + direction[1];
            Position candidate = new Position(nextX, nextY);

            if (!maze.isWalkable(candidate)) {
                continue;
            }

            int newDistance = heroPosition.getManhattanDistance(candidate);

            if (newDistance < bestDistance) {
                bestDistance = newDistance;
                bestPosition = candidate;
            }
        }

        return bestPosition;
    }
}
