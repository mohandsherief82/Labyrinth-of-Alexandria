package com.alexu.cse223.labyrinth.domain.creation.factories;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.ShortestPathChaseStrategy;

/**
 * Factory for {@code Level#HARD}. Creates enemies with a
 * {@link ShortestPathChaseStrategy} at a factory-selected position. Hard uses
 * a long spawn band far from the entrance.
 *
 * <p>The movement strategy is deterministic (A* shortest path) and uses no
 * seed. The seed is used only for spawn-selection randomness so that where
 * hard enemies appear is reproducible.</p>
 */
public class HardLevelFactory extends BaseLevelContentFactory {

    /**
     * Constructs a hard-level factory using the given seed.
     *
     * @param seed the seed used to initialise the random source for spawn
     *             selection
     */
    public HardLevelFactory(long seed) {
        super(seed);
    }

    @Override
    public Enemy createEnemy() {
        Position pos = selectSpawn();
        this.taken.add(pos);

        return new Enemy(
                pos,
                new ShortestPathChaseStrategy()
        );
    }

    @Override
    protected int getMinSpawnDistance() {
        return 8;
    }

    @Override
    protected int getMaxSpawnDistance() {
        return 15;
    }
}
