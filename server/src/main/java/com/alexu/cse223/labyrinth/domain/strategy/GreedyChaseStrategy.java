package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeReader;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;

/**
 * {@link EnemyMovementStrategy} implementation that greedily reduces Manhattan
 * distance to the hero within sensing radius {@code R} (defined by
 * {@link #senseRadius}), and falls back to a random valid step otherwise.
 *
 * <p>Used for {@code Level#MEDIUM}. The fallback random movement delegates to
 * {@link RandomWalkStrategy}, avoiding duplicated logic. The strategy is backed
 * by a seeded {@link RandomSource} so that enemy behaviour is deterministic and
 * unit-testable.</p>
 */
public class GreedyChaseStrategy implements EnemyMovementStrategy {
    private final int senseRadius;
    private final RandomWalkStrategy randomWalk;

    /**
     * Constructs a greedy chase strategy with the given sensing radius and seed.
     *
     * @param r    the sensing radius; the enemy only chases the hero when within
     *             this distance, otherwise it walks randomly
     * @param seed the seed used to initialise the underlying random source for
     *             the fallback random walk; the same seed always produces the
     *             same sequence of moves
     */
    public GreedyChaseStrategy(int r, long seed) {
        this.senseRadius = r;
        this.randomWalk = new RandomWalkStrategy(seed);
    }

    /**
     * Computes the next {@link Position} for the given {@link com.alexu.cse223.labyrinth.domain.model.Enemy} inside the
     * {@link MazeReader} relative to {@code heroPosition}.
     *
     * @param currEnemyPosition current {@link Position} of the chasing enemy
     * @param maze         the maze reader used to check walkable cells
     * @param heroPosition the target {@link Position} the enemy is trying to reach,
     *                     or {@code null} if unknown or out of range
     * @return the new {@link Position} of the moved {@link com.alexu.cse223.labyrinth.domain.model.Enemy}, or its current
     *         {@link Position} if no valid move is available
     */
    @Override
    public Position nextMove(Position currEnemyPosition, MazeReader maze, Position heroPosition) {
        if (heroPosition == null) {
            return currEnemyPosition;
        }

        if (currEnemyPosition.getSquareDistance(heroPosition) > senseRadius * senseRadius) {
            return randomWalk.nextMove(currEnemyPosition, maze, null);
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
}
