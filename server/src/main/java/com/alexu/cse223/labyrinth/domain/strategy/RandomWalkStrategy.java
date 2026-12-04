package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.MazeReader;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link EnemyMovementStrategy} implementation that selects a move uniformly
 * at random among legal neighboring positions in the {@link MazeReader}.
 *
 * <p>Used for {@code Level#EASY}. The strategy is backed by a seeded
 * {@link RandomSource} so that enemy movement is deterministic and
 * unit-testable.</p>
 */
public class RandomWalkStrategy implements EnemyMovementStrategy {
    private final RandomSource randomizer;

    /**
     * Constructs a random walk strategy using the given seed.
     *
     * @param seed the seed used to initialise the underlying random source;
     *             the same seed always produces the same sequence of moves
     */
    public RandomWalkStrategy(long seed) {
        this.randomizer = new SeededRandomSource(seed);
    }

    /**
     * Constructs a random walk strategy using the given random source.
     *
     * @param randomSource the random source injected to build the object
     */
    public RandomWalkStrategy(RandomSource randomSource) {
        this.randomizer = randomSource;
    }

    /**
     * Computes the next {@link Position} for the given {@link Enemy} by choosing
     * uniformly at random among legal neighboring positions in the {@link MazeReader}.
     *
     * @param currEnemyPosition current {@link Position} of the chasing enemy
     * @param maze         the maze reader used to check legal neighboring positions
     * @param heroPosition the hero's current {@link Position}, or {@code null} if unused/unavailable
     * @return a randomly selected legal neighboring {@link Position}, or the enemy's
     *         current position if no legal move exists
     */
    @Override
    public Position nextMove(Position currEnemyPosition, MazeReader maze, Position heroPosition) {
        if (heroPosition == null) {
            return currEnemyPosition;
        }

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

        return candidates.get(randomizer.nextInt(candidates.size()));
    }
}
