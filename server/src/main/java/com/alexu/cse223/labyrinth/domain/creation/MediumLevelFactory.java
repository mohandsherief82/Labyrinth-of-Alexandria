package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.GreedyChaseStrategy;

public class MediumLevelFactory implements LevelContentFactory {

    private final RandomSource randomizer;

    public MediumLevelFactory(long seed) {
        this.randomizer = new SeededRandomSource(seed);
    }

    public MediumLevelFactory(RandomSource randomSource) {
        this.randomizer = randomSource;
    }

    @Override
    public Enemy createEnemy(Position pos) {
        return new Enemy(
                pos,
                // TODO: Check on the idea of the radius for medium enemy. :) البتاعه دي مزاولاني كل شوية الاقي حاجة حمرا تطلع هيا
                new GreedyChaseStrategy(5, this.randomizer.nextLong())
        );
    }
}
