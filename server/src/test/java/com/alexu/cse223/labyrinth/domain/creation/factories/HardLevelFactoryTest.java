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

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HardLevelFactoryTest {

    @Mock
    Maze maze;

    private void prepareMaze(int width, int height, Position entrance) {
        when(maze.getWidth()).thenReturn(width);
        when(maze.getHeight()).thenReturn(height);
        when(maze.getEntrance()).thenReturn(entrance);
        when(maze.getCell(any(Position.class))).thenAnswer(call -> new Floor(call.getArgument(0)));
    }

    private HardLevelFactory newFactory(long seed) {
        HardLevelFactory factory = new HardLevelFactory(seed);
        factory.setMaze(maze);
        return factory;
    }

    @Test
    @DisplayName("createEnemy returns non-null Enemy at a valid spawn position")
    void createEnemyReturnsEnemyAtValidPosition() {
        prepareMaze(10, 10, new Position(1, 1));
        HardLevelFactory factory = newFactory(42L);

        Enemy enemy = factory.createEnemy();

        assertNotNull(enemy);
        Position pos = enemy.getPosition();
        assertNotNull(pos);
        assertTrue(maze.getCell(pos).allowsEnemy());
        assertNotEquals(new Position(1, 1), pos);
    }

    @Test
    @DisplayName("createGem returns non-null Gem at a valid spawn position")
    void createGemReturnsGemAtValidPosition() {
        prepareMaze(10, 10, new Position(1, 1));
        HardLevelFactory factory = newFactory(42L);

        Gem gem = factory.createGem();

        assertNotNull(gem);
        Position pos = gem.getLocation();
        assertNotNull(pos);
        assertTrue(maze.getCell(pos).allowsEnemy());
        assertNotEquals(new Position(1, 1), pos);
    }

    @Test
    @DisplayName("Multiple createEnemy calls return distinct Enemy instances")
    void multipleCallsReturnDistinctEnemies() {
        prepareMaze(10, 10, new Position(1, 1));
        HardLevelFactory factory = newFactory(1L);

        Enemy e1 = factory.createEnemy();
        Enemy e2 = factory.createEnemy();
        Enemy e3 = factory.createEnemy();

        assertNotSame(e1, e2);
        assertNotSame(e1, e3);
        assertNotSame(e2, e3);
    }

    @Test
    @DisplayName("createEnemy never returns the entrance position")
    void createEnemyNeverReturnsEntrance() {
        prepareMaze(10, 10, new Position(5, 5));
        HardLevelFactory factory = newFactory(1L);

        Set<Position> seen = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            Enemy enemy = factory.createEnemy();
            seen.add(enemy.getPosition());
        }

        assertFalse(seen.contains(new Position(5, 5)));
    }

    @Test
    @DisplayName("Same seed produces factories that create enemies at the same positions")
    void sameSeedProducesSameSpawnPositions() {
        prepareMaze(10, 10, new Position(1, 1));
        HardLevelFactory factory1 = new HardLevelFactory(12345L);
        HardLevelFactory factory2 = new HardLevelFactory(12345L);
        factory1.setMaze(maze);
        factory2.setMaze(maze);

        Position p1 = factory1.createEnemy().getPosition();
        Position p2 = factory2.createEnemy().getPosition();

        assertEquals(p1, p2);
    }

    @Test
    @DisplayName("createEnemy throws when maze is not set")
    void createEnemyThrowsWhenMazeNotSet() {
        HardLevelFactory factory = new HardLevelFactory(1L);

        assertThrows(IllegalStateException.class, factory::createEnemy);
    }

    @Test
    @DisplayName("HardLevelFactory implements LevelContentFactory")
    void hardFactoryImplementsInterface() {
        HardLevelFactory factory = new HardLevelFactory(1L);
        assertInstanceOf(LevelContentFactory.class, factory);
    }

    @Test
    @DisplayName("Hard spawn positions are within the hard distance band (8-15 from entrance)")
    void hardSpawnWithinDistanceBand() {
        prepareMaze(15, 15, new Position(1, 1));
        HardLevelFactory factory = newFactory(1L);

        for (int i = 0; i < 20; i++) {
            Enemy enemy = factory.createEnemy();
            Position pos = enemy.getPosition();
            int dist = new Position(1, 1).getManhattanDistance(pos);
            assertTrue(dist >= 8 && dist <= 15,
                "Hard spawn at " + pos + " is " + dist + " from entrance, expected 8-15");
        }
    }

    @Test
    @DisplayName("Hard createGem positions are within the hard distance band (8-15 from entrance)")
    void hardGemWithinDistanceBand() {
        prepareMaze(15, 15, new Position(1, 1));
        HardLevelFactory factory = newFactory(1L);

        for (int i = 0; i < 20; i++) {
            Gem gem = factory.createGem();
            Position pos = gem.getLocation();
            int dist = new Position(1, 1).getManhattanDistance(pos);
            assertTrue(dist >= 8 && dist <= 15,
                "Hard gem at " + pos + " is " + dist + " from entrance, expected 8-15");
        }
    }

    @Test
    @DisplayName("Hard factory does not reuse taken positions across createEnemy and createGem")
    void hardNoReusedPositions() {
        prepareMaze(15, 15, new Position(1, 1));
        HardLevelFactory factory = newFactory(1L);

        Set<Position> seen = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            seen.add(factory.createEnemy().getPosition());
            seen.add(factory.createGem().getLocation());
        }

        assertEquals(20, seen.size(), "Expected 20 distinct positions, got " + seen.size());
    }

    @Test
    @DisplayName("Hard factory falls back to any valid cell when the band is empty on a tiny maze")
    void hardFallbackOnTinyMaze() {
        // On 8x8 with entrance at (0,0), max distance is ~12, so band 8-15 may be empty
        prepareMaze(8, 8, new Position(0, 0));
        HardLevelFactory factory = newFactory(1L);

        Enemy enemy = factory.createEnemy();
        assertNotNull(enemy);
        assertTrue(maze.getCell(enemy.getPosition()).allowsEnemy());
    }
}
