package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MediumEnemyFactoryTest {

    @Test
    @DisplayName("createEnemy with seed constructor returns Enemy at given position")
    void createEnemyWithSeedReturnsEnemyAtPosition() {
        MediumEnemyFactory factory = new MediumEnemyFactory(42L);
        Enemy enemy = factory.createEnemy(new Position(3, 7));

        assertNotNull(enemy);
        assertEquals(new Position(3, 7), enemy.getPosition());
    }

    @Test
    @DisplayName("createEnemy with RandomSource constructor returns Enemy at given position")
    void createEnemyWithRandomSourceReturnsEnemyAtPosition() {
        MediumEnemyFactory factory = new MediumEnemyFactory(99L);
        Enemy enemy = factory.createEnemy(new Position(10, 20));

        assertNotNull(enemy);
        assertEquals(new Position(10, 20), enemy.getPosition());
    }

    @Test
    @DisplayName("Multiple createEnemy calls return distinct Enemy instances")
    void multipleCallsReturnDistinctEnemies() {
        MediumEnemyFactory factory = new MediumEnemyFactory(1L);

        Enemy e1 = factory.createEnemy(new Position(0, 0));
        Enemy e2 = factory.createEnemy(new Position(0, 0));
        Enemy e3 = factory.createEnemy(new Position(0, 0));

        assertNotSame(e1, e2);
        assertNotSame(e1, e3);
        assertNotSame(e2, e3);
    }

    @Test
    @DisplayName("Same seed produces factories that create enemies at specified positions")
    void sameSeedProducesFactoriesCreatingEnemiesAtSpecifiedPositions() {
        MediumEnemyFactory factory1 = new MediumEnemyFactory(12345L);
        MediumEnemyFactory factory2 = new MediumEnemyFactory(12345L);

        Enemy e1 = factory1.createEnemy(new Position(1, 2));
        Enemy e2 = factory2.createEnemy(new Position(3, 4));

        assertEquals(new Position(1, 2), e1.getPosition());
        assertEquals(new Position(3, 4), e2.getPosition());
    }

    @Test
    @DisplayName("Different seeds produce factories that create enemies at specified positions")
    void differentSeedsProduceFactoriesCreatingEnemiesAtSpecifiedPositions() {
        MediumEnemyFactory factory1 = new MediumEnemyFactory(1L);
        MediumEnemyFactory factory2 = new MediumEnemyFactory(2L);

        Enemy e1 = factory1.createEnemy(new Position(5, 5));
        Enemy e2 = factory2.createEnemy(new Position(6, 6));

        assertEquals(new Position(5, 5), e1.getPosition());
        assertEquals(new Position(6, 6), e2.getPosition());
    }

    @Test
    @DisplayName("createEnemy never returns null")
    void createEnemyNeverReturnsNull() {
        MediumEnemyFactory factory = new MediumEnemyFactory(0L);

        for (int i = 0; i < 10; i++) {
            Enemy enemy = factory.createEnemy(new Position(i, i));
            assertNotNull(enemy, "Enemy at position (" + i + ", " + i + ") should not be null");
        }
    }
}
