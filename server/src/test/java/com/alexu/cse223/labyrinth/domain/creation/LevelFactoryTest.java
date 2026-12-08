
package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LevelFactoryTest {

    @Test
    @DisplayName("creates an enemy and a gem at the given position")
    void testFactory() {
        EasyLevelFactory easy = new EasyLevelFactory(1);
        MediumLevelFactory medium = new MediumLevelFactory(1);
        HardLevelFactory hard = new HardLevelFactory();

        Position position = new Position(1, 1);

        Enemy easyEnemy = easy.createEnemy(position);
        Enemy mediumEnemy = medium.createEnemy(position);
        Enemy HardEnemy = hard.createEnemy(position);

        assertEquals(position, easyEnemy.getPosition());
        assertEquals(position, mediumEnemy.getPosition());
        assertEquals(position, HardEnemy.getPosition());
    }
}
