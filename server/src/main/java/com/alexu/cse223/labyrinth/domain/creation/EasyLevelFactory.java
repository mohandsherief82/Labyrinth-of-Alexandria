package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.RandomWalkStrategy;

/**
 * Factory for {@code Level#EASY}. Creates enemies with a
 * {@link RandomWalkStrategy} (uniformly random choice among legal neighbours)
 * and gems at the requested position.
 *
 * <p>The seed is injected through the constructor so that every random
 * decision in an easy-level enemy's movement can be traced back to a single,
 * reproducible seed.</p>
 */
public class EasyLevelFactory implements LevelContentFactory {
    private final RandomSource randomizer;

    /**
     * Constructs an easy-level factory using the given seed.
     *
     * @param seed the seed used to initialise the random walk strategy for
     *             enemies created by this factory
     */
    public EasyLevelFactory(long seed) {
        this.randomizer = new SeededRandomSource(seed);
    }

    public EasyLevelFactory(RandomSource randomSource) {
        this.randomizer = randomSource;
    }

    /**
     * Creates an {@link Enemy} at the given {@link Position}, wired with a
     * {@link RandomWalkStrategy} that uses a seed derived from this factory's
     * seed.
     *
     * @param pos the starting {@link Position} of the enemy
     * @return a new {@link Enemy} instance with a random-walk strategy assigned
     */
    @Override
    public Enemy createEnemy(Position pos) {
        return new Enemy(
                pos,
                new RandomWalkStrategy(new SeededRandomSource(this.randomizer.nextLong()))
        );
    }
}
