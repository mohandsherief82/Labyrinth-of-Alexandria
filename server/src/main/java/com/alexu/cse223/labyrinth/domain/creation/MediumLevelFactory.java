package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.strategy.GreedyChaseStrategy;

public class MediumLevelFactory implements LevelContentFactory {

    private final long seed;

    public MediumLevelFactory(long seed) {
        this.seed = seed;
    }

    @Override
    public Enemy createEnemy(Position pos) {
        return new Enemy(
                pos,
                // TODO: Check on the idea of the radius for medium enemy.
                new GreedyChaseStrategy(5, seed)
        );
    }
}
