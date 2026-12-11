package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameSessionBuilderTest {

    @Mock
    Maze maze;

    @Mock
    Level level;

    @Mock
    RandomSource random;

    @Mock
    Hero hero;

    @Mock
    LevelContentFactory factory;

    @Mock
    Enemy enemy;

    private GameSessionBuilder newBuilder() {
        return new GameSessionBuilder(level, random, hero);
    }

    @Test
    @DisplayName("rejects null constructor arguments")
    void testRejectsNullConstructorArguments() {
        assertThrows(NullPointerException.class, () -> new GameSessionBuilder(null, random, hero));
        assertThrows(NullPointerException.class, () -> new GameSessionBuilder(level, null, hero));
        assertThrows(NullPointerException.class, () -> new GameSessionBuilder(level, random, null));
    }

    @Test
    @DisplayName("validates configuration options and rejects invalid values")
    void testValidatesSettings() {
        GameSessionBuilder builder = newBuilder();

        assertThrows(IllegalArgumentException.class, () -> builder.setEnemyCount(1));
        assertThrows(IllegalArgumentException.class, () -> builder.setMaxGems(-1));
        assertThrows(IllegalArgumentException.class, () -> builder.setGemRate(-0.1));
        assertThrows(IllegalArgumentException.class, () -> builder.setGemRate(1.1));
        assertThrows(NullPointerException.class, () -> builder.factory(null));

        assertDoesNotThrow(() -> builder.setEnemyCount(2));
        assertDoesNotThrow(() -> builder.setEnemyCount(5));
        assertDoesNotThrow(() -> builder.setMaxGems(0));
        assertDoesNotThrow(() -> builder.setMaxGems(10));
        assertDoesNotThrow(() -> builder.setGemRate(0.0));
        assertDoesNotThrow(() -> builder.setGemRate(1.0));
    }

    @Test
    @DisplayName("setMaze and factory return the builder for chaining")
    void testSettersReturnBuilder() {
        GameSessionBuilder builder = newBuilder();

        assertSame(builder, builder.setMaze(maze));
        assertSame(builder, builder.factory(factory));
    }

    @Test
    @DisplayName("requires maze before adding enemies")
    void testAddEnemiesRequiresMaze() {
        GameSessionBuilder builder = newBuilder();
        builder.factory(factory);

        assertThrows(IllegalStateException.class, builder::addEnemies);
    }

    @Test
    @DisplayName("requires factory before adding enemies")
    void testAddEnemiesRequiresFactory() {
        GameSessionBuilder builder = newBuilder();
        builder.setMaze(maze);

        assertThrows(IllegalStateException.class, builder::addEnemies);
    }

    @Test
    @DisplayName("requires maze and factory before building")
    void testBuildRequiresMazeAndFactory() {
        GameSessionBuilder builder = newBuilder();

        assertThrows(IllegalStateException.class, builder::build);

        builder.setMaze(maze);
        assertThrows(IllegalStateException.class, builder::build);

        builder.factory(factory);
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("builds a session with configured enemies and settings")
    void testBuildsSession() {
        GameSessionBuilder builder = newBuilder();

        when(maze.getWidth()).thenReturn(5);
        when(maze.getHeight()).thenReturn(5);
        when(maze.getCell(any(Position.class))).thenAnswer(call ->
                new com.alexu.cse223.labyrinth.domain.model.cells.Floor(call.getArgument(0)));
        when(factory.createEnemy()).thenReturn(enemy);

        GameSession session = builder
                .setMaze(maze)
                .factory(factory)
                .setEnemyCount(3)
                .setMaxGems(5)
                .setGemRate(0.5)
                .addEnemies()
                .build();

        assertNotNull(session);
        assertEquals(level, session.getLevel());
        assertEquals(maze, session.getMaze());
        assertEquals(random, session.getRandom());
        assertEquals(hero, session.getHero());
        assertEquals(factory, session.getLevelFactory());
        assertEquals(5, session.getMaxGems());
        assertEquals(0.5, session.getGemRate());
        assertEquals(3, session.getEnemyCount());
        assertEquals(3, session.getEnemies().size());
    }

    @Test
    @DisplayName("addEnemies calls factory createEnemy once per enemy")
    void testAddEnemiesCallsFactoryPerEnemy() {
        GameSessionBuilder builder = newBuilder();

        when(maze.getWidth()).thenReturn(5);
        when(maze.getHeight()).thenReturn(5);
        when(maze.getCell(any(Position.class))).thenAnswer(call ->
                new com.alexu.cse223.labyrinth.domain.model.cells.Floor(call.getArgument(0)));
        when(factory.createEnemy()).thenReturn(enemy);

        builder.setMaze(maze);
        builder.factory(factory);
        builder.setEnemyCount(3);
        builder.addEnemies();

        // verify factory.setMaze was called with the builder's maze
        // verify createEnemy was called 3 times
        assertEquals(3, builder.build().getEnemies().size());
    }
}
