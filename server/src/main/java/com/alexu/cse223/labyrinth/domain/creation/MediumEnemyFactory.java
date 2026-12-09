package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.GreedyChaseStrategy;

/**
 * Factory for {@code Level#MEDIUM}. Creates enemies with a
 * {@link GreedyChaseStrategy} at the requested position.
 */
public class MediumEnemyFactory implements EnemyFactory {

    private final RandomSource randomizer;

    public MediumEnemyFactory(long seed) {
        this.randomizer = new SeededRandomSource(seed);
    }

    /**
     * Creates an {@link Enemy} at the given {@link Position}, wired with a
     * {@link GreedyChaseStrategy} that uses a seed derived from this factory's
     * seed.
     *
     * @param pos the starting {@link Position} of the enemy
     * @return a new {@link Enemy} instance with a random-walk strategy assigned
     */
    @Override
    public Enemy createEnemy(Position pos) {
        return new Enemy(
                pos,
                // TODO: Check on the idea of the radius for medium enemy. :) البتاعه دي مزاولاني كل شوية الاقي حاجة حمرا تطلع هيا
                new GreedyChaseStrategy(5, this.randomizer.nextLong())
        );
    }
}
