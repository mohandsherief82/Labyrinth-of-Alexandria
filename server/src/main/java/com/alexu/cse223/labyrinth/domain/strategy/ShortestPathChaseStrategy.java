package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

class ShortestPathChaseStrategy implements EnemyMovementStrategy {
    @Override
    public Position nextMove(Enemy e) {
        return e.getPosition();
    }
}
