package com.alexu.cse223.labyrinth.domain.creation.factories;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.RandomWalkStrategy;

/**
 * Factory for {@code Level#EASY}. Creates enemies with a
 * {@link RandomWalkStrategy} (uniformly random choice among legal neighbours)
 * and gems at a factory-selected position.
 *
 * <p>The seed is injected through the constructor so that every random
 * decision in an easy-level enemy's movement and spawn selection can be traced
 * back to a single, reproducible seed. Easy uses a short spawn band close to
 * the entrance.</p>
 */
public class EasyLevelFactory extends BaseLevelContentFactory {

    /**
     * Constructs an easy-level factory using the given seed.
     *
     * @param seed the seed used to initialise the random walk strategy for
     *             enemies created by this factory
     */
    public EasyLevelFactory(long seed) {
        super(seed);
    }

    @Override
    public Enemy createEnemy() {
        Position pos = this.selectSpawn();

        this.taken.add(pos);

        return new Enemy(
                pos,
                new RandomWalkStrategy(new SeededRandomSource(this.randomizer.nextLong()))
        );
    }

    @Override
    protected int getMinSpawnDistance() {
        return 2;
    }

    @Override
    protected int getMaxSpawnDistance() {
        return 6;
    }

    @Override
    public LevelContentFactory createNew(long seed) {
        return new EasyLevelFactory(seed);
    }
}
