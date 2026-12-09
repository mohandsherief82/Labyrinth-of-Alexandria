package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnemyFactoryTest {

    @Test
    @DisplayName("EasyEnemyFactory creates an enemy at the given position")
    void easyFactoryCreatesEnemyAtPosition() {
        EnemyFactory factory = new EasyEnemyFactory(42L);
        Enemy enemy = factory.createEnemy(new Position(3, 5));

        assertNotNull(enemy);
        assertEquals(new Position(3, 5), enemy.getPosition());
    }

    @Test
    @DisplayName("MediumEnemyFactory creates an enemy at the given position")
    void mediumFactoryCreatesEnemyAtPosition() {
        EnemyFactory factory = new MediumEnemyFactory(42L);
        Enemy enemy = factory.createEnemy(new Position(7, 2));

        assertNotNull(enemy);
        assertEquals(new Position(7, 2), enemy.getPosition());
    }

    @Test
    @DisplayName("HardEnemyFactory creates an enemy at the given position")
    void hardFactoryCreatesEnemyAtPosition() {
        EnemyFactory factory = new HardEnemyFactory();
        Enemy enemy = factory.createEnemy(new Position(5, 5));

        assertNotNull(enemy);
        assertEquals(new Position(5, 5), enemy.getPosition());
    }

    @Test
    @DisplayName("Each factory produces a distinct Enemy instance")
    void eachFactoryProducesDistinctEnemy() {
        EnemyFactory easy = new EasyEnemyFactory(1L);
        EnemyFactory medium = new MediumEnemyFactory(1L);
        EnemyFactory hard = new HardEnemyFactory();

        Position pos = new Position(0, 0);

        Enemy e1 = easy.createEnemy(pos);
        Enemy e2 = medium.createEnemy(pos);
        Enemy e3 = hard.createEnemy(pos);

        assertNotSame(e1, e2);
        assertNotSame(e1, e3);
        assertNotSame(e2, e3);
    }

    @Test
    @DisplayName("EasyEnemyFactory implements EnemyFactory")
    void easyFactoryImplementsInterface() {
        EnemyFactory factory = new EasyEnemyFactory(1L);
        assertInstanceOf(EnemyFactory.class, factory);
    }

    @Test
    @DisplayName("MediumEnemyFactory implements EnemyFactory")
    void mediumFactoryImplementsInterface() {
        EnemyFactory factory = new MediumEnemyFactory(1L);
        assertInstanceOf(EnemyFactory.class, factory);
    }

    @Test
    @DisplayName("HardEnemyFactory implements EnemyFactory")
    void hardFactoryImplementsInterface() {
        EnemyFactory factory = new HardEnemyFactory();
        assertInstanceOf(EnemyFactory.class, factory);
    }
}