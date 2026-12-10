package com.alexu.cse223.labyrinth.domain.creation.factories;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.cells.Floor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LevelContentFactoryTest {

    @Mock
    Maze maze;

    private void prepareMaze(int width, int height, Position entrance) {
        when(maze.getWidth()).thenReturn(width);
        when(maze.getHeight()).thenReturn(height);
        when(maze.getEntrance()).thenReturn(entrance);
        when(maze.getCell(any(Position.class))).thenAnswer(call -> new Floor(call.getArgument(0)));
    }

    @Test
    @DisplayName("Easy factory creates enemy and gem at valid positions")
    void easyFactoryCreatesContentAtValidPositions() {
        prepareMaze(10, 10, new Position(1, 1));
        LevelContentFactory factory = new EasyLevelFactory(42L);
        factory.setMaze(maze);

        Enemy enemy = factory.createEnemy();
        Gem gem = factory.createGem();

        assertNotNull(enemy);
        assertNotNull(gem);
        assertTrue(maze.getCell(enemy.getPosition()).allowsEnemy());
        assertTrue(maze.getCell(gem.getLocation()).allowsEnemy());
        assertNotEquals(new Position(1, 1), enemy.getPosition());
        assertNotEquals(new Position(1, 1), gem.getLocation());
    }

    @Test
    @DisplayName("Medium factory creates enemy and gem at valid positions")
    void mediumFactoryCreatesContentAtValidPositions() {
        prepareMaze(10, 10, new Position(1, 1));
        LevelContentFactory factory = new MediumLevelFactory(42L);
        factory.setMaze(maze);

        Enemy enemy = factory.createEnemy();
        Gem gem = factory.createGem();

        assertNotNull(enemy);
        assertNotNull(gem);
        assertTrue(maze.getCell(enemy.getPosition()).allowsEnemy());
        assertTrue(maze.getCell(gem.getLocation()).allowsEnemy());
    }

    @Test
    @DisplayName("Hard factory creates enemy and gem at valid positions")
    void hardFactoryCreatesContentAtValidPositions() {
        prepareMaze(10, 10, new Position(1, 1));
        LevelContentFactory factory = new HardLevelFactory(42L);
        factory.setMaze(maze);

        Enemy enemy = factory.createEnemy();
        Gem gem = factory.createGem();

        assertNotNull(enemy);
        assertNotNull(gem);
        assertTrue(maze.getCell(enemy.getPosition()).allowsEnemy());
        assertTrue(maze.getCell(gem.getLocation()).allowsEnemy());
    }

    @Test
    @DisplayName("Each factory produces distinct Enemy instances")
    void eachFactoryProducesDistinctEnemies() {
        prepareMaze(10, 10, new Position(1, 1));
        LevelContentFactory easy = new EasyLevelFactory(1L);
        LevelContentFactory medium = new MediumLevelFactory(1L);
        LevelContentFactory hard = new HardLevelFactory(1L);
        easy.setMaze(maze);
        medium.setMaze(maze);
        hard.setMaze(maze);

        Position pos = new Position(0, 0);
        Enemy e1 = easy.createEnemy();
        Enemy e2 = medium.createEnemy();
        Enemy e3 = hard.createEnemy();

        assertNotSame(e1, e2);
        assertNotSame(e1, e3);
        assertNotSame(e2, e3);
    }

    @Test
    @DisplayName("createEnemy never returns null for any factory")
    void createEnemyNeverReturnsNull() {
        prepareMaze(10, 10, new Position(1, 1));
        LevelContentFactory[] factories = {
                new EasyLevelFactory(0L),
                new MediumLevelFactory(0L),
                new HardLevelFactory(0L)
        };

        for (LevelContentFactory factory : factories) {
            factory.setMaze(maze);
            for (int i = 0; i < 10; i++) {
                Enemy enemy = factory.createEnemy();
                assertNotNull(enemy, "Enemy should not be null");
            }
        }
    }

    @Test
    @DisplayName("createGem never returns null for any factory")
    void createGemNeverReturnsNull() {
        prepareMaze(10, 10, new Position(1, 1));
        LevelContentFactory[] factories = {
                new EasyLevelFactory(0L),
                new MediumLevelFactory(0L),
                new HardLevelFactory(0L)
        };

        for (LevelContentFactory factory : factories) {
            factory.setMaze(maze);
            for (int i = 0; i < 10; i++) {
                Gem gem = factory.createGem();
                assertNotNull(gem, "Gem should not be null");
            }
        }
    }
}
