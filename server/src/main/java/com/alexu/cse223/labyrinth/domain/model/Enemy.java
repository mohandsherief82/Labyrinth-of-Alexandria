package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;

public class Enemy {
    Position position;
    EnemyMovementStrategy strategy;

    public Position getPosition() {
        return this.position;
    }

    public void move() {}
}
