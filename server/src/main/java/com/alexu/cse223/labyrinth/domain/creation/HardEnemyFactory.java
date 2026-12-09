package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.strategy.ShortestPathChaseStrategy;

/**
 * Factory for {@code Level#HARD}. Creates enemies with a
 * {@link ShortestPathChaseStrategy} at the requested position.
 */
public class HardEnemyFactory implements EnemyFactory {

    /**
     * Creates an {@link Enemy} at the given {@link Position}, wired with a
     * {@link ShortestPathChaseStrategy} that uses a seed derived from this factory's
     * seed.
     *
     * @param pos the starting {@link Position} of the enemy
     * @return a new {@link Enemy} instance with a random-walk strategy assigned
     */
    @Override
    public Enemy createEnemy(Position pos) {
        return new Enemy(
                pos,
                new ShortestPathChaseStrategy()
        );
    }
}
