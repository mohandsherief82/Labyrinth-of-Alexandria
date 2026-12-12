package com.alexu.cse223.labyrinth.domain.creation.factories;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.GreedyChaseStrategy;

/**
 * Factory for {@code Level#MEDIUM}. Creates enemies with a
 * {@link GreedyChaseStrategy} at a factory-selected position. Medium uses a
 * mid-range spawn band from the entrance.
 */
public class MediumLevelFactory extends BaseLevelContentFactory {

    /**
     * Constructs a medium-level factory using the given seed.
     *
     * @param seed the seed used to initialise the random source for spawn
     *             selection
     */
    public MediumLevelFactory(long seed) {
        super(seed);
    }

    @Override
    public Enemy createEnemy() {
        Position pos = selectSpawn();
        this.taken.add(pos);

        return new Enemy(
                pos,
                new GreedyChaseStrategy(5, this.randomizer.nextLong())
        );
    }

    @Override
    protected int getMinSpawnDistance() {
        return 5;
    }

    @Override
    protected int getMaxSpawnDistance() {
        return 10;
    }

    @Override
    public LevelContentFactory createNew(long seed) {
        return new MediumLevelFactory(seed);
    }
}
