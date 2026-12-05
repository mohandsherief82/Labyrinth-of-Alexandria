package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.strategy.ShortestPathChaseStrategy;

public class HardLevelFactory implements LevelContentFactory {
    @Override
    public Enemy createEnemy(Position pos) {
        return new Enemy(
                pos,
                new ShortestPathChaseStrategy()
        );
    }
}
