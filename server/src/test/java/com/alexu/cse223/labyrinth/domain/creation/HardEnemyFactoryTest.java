package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HardEnemyFactoryTest {

    @Test
    @DisplayName("createEnemy returns Enemy at given position")
    void createEnemyReturnsEnemyAtPosition() {
        HardEnemyFactory factory = new HardEnemyFactory();
        Enemy enemy = factory.createEnemy(new Position(3, 7));

        assertNotNull(enemy);
        assertEquals(new Position(3, 7), enemy.getPosition());
    }

    @Test
    @DisplayName("Multiple createEnemy calls return distinct Enemy instances")
    void multipleCallsReturnDistinctEnemies() {
        HardEnemyFactory factory = new HardEnemyFactory();

        Enemy e1 = factory.createEnemy(new Position(0, 0));
        Enemy e2 = factory.createEnemy(new Position(0, 0));
        Enemy e3 = factory.createEnemy(new Position(0, 0));

        assertNotSame(e1, e2);
        assertNotSame(e1, e3);
        assertNotSame(e2, e3);
    }

    @Test
    @DisplayName("Multiple HardEnemyFactory instances create enemies at different positions")
    void multipleFactoriesCreateEnemiesAtDifferentPositions() {
        HardEnemyFactory factory1 = new HardEnemyFactory();
        HardEnemyFactory factory2 = new HardEnemyFactory();

        Enemy e1 = factory1.createEnemy(new Position(1, 2));
        Enemy e2 = factory2.createEnemy(new Position(3, 4));

        assertEquals(new Position(1, 2), e1.getPosition());
        assertEquals(new Position(3, 4), e2.getPosition());
    }

    @Test
    @DisplayName("createEnemy never returns null")
    void createEnemyNeverReturnsNull() {
        HardEnemyFactory factory = new HardEnemyFactory();

        for (int i = 0; i < 10; i++) {
            Enemy enemy = factory.createEnemy(new Position(i, i));
            assertNotNull(enemy, "Enemy at position (" + i + ", " + i + ") should not be null");
        }
    }
}
