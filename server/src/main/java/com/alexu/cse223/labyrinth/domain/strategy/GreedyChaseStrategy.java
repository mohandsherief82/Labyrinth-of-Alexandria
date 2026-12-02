package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Maze;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link EnemyMovementStrategy} implementation that greedily reduces Manhattan
 * distance to the hero within sensing radius {@code R} (defined by {@link #senseRadius}),
 * and falls back to a random valid step otherwise.
 */
class GreedyChaseStrategy implements EnemyMovementStrategy {
    private final int senseRadius;
    private final RandomSeedSource randomizer;

    public GreedyChaseStrategy(int r, RandomSeedSource randomizer) {
        this.senseRadius = r;
        this.randomizer = randomizer;
    }

    /**
     * Computes the next {@link Position} for the given {@link Enemy} inside the
     * {@link Maze} relative to {@code heroPosition}.
     *
     * @param currEnemyPosition current {@link Position} of the chasing enemy
     * @param maze         the game {@link Maze} object, containing different types of cells
     * @param heroPosition the target {@link Position} the enemy is trying to reach,
     *                     or {@code null} if unknown or out of range
     * @return the new {@link Position} of the moved {@link Enemy}, or its current
     *         {@link Position} if no valid move is available
     */
    @Override
    public Position nextMove(Position currEnemyPosition, Maze maze, Position heroPosition) {
        if (heroPosition == null) {
            return currEnemyPosition;
        }

        if (currEnemyPosition.getSquareDistance(heroPosition) > senseRadius * senseRadius) {
            // Move randomly.
            return null;  // placeholder for now.
        }

        int bestDistance = Integer.MAX_VALUE;
        Position bestPosition = currEnemyPosition;

        for (int[] direction : CARDINAL_DIRECTIONS) {
            int nextX = currEnemyPosition.getX() + direction[0];
            int nextY = currEnemyPosition.getY() + direction[1];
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

    /** */
    private Position getRandomMove(Position currEnemyPosition, Maze maze, Position heroPosition) {
        List<Position> candidates = new ArrayList<>();

        for (int[] direction : CARDINAL_DIRECTIONS) {
            Position candidate = new Position(
                    currEnemyPosition.getX() + direction[0],
                    currEnemyPosition.getY() + direction[1]
            );

            if (maze.isWalkable(candidate)) {
                candidates.add(candidate);
            }
        }

        if (candidates.isEmpty()) {
            return currEnemyPosition;
        }

        // TODO: Verify that it won't take bound in the choice of the random number.
        return candidates.get(randomizer.nextInt(candidates.size()));
    }
}
