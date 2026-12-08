
package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.model.cells.Floor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionBuilderTest {

    @Mock
    Maze maze;

    private void prepareMaze(int width, int height) {
        when(maze.getWidth()).thenReturn(width);
        when(maze.getHeight()).thenReturn(height);
        when(maze.getEntrance()).thenReturn(new Position(0, 0));
        when(maze.getCell(any(Position.class))).thenAnswer(call -> new Floor(call.getArgument(0)));
    }

    private void registerFactory() {
        LevelRegistryImpl.getInstance().register(Level.EASY, new EasyLevelFactory(1));
    }

    @Test
    @DisplayName("rejects invalid settings")
    void testValidatesSettings() {
        SessionBuilder builder = new SessionBuilder();

        assertThrows(IllegalArgumentException.class, () -> builder.setPlayerName(null));
        assertThrows(IllegalArgumentException.class, () -> builder.setPlayerName(" "));
        assertThrows(IllegalArgumentException.class, () -> builder.setEnemyCount(1));
        assertThrows(IllegalArgumentException.class, () -> builder.setMaxGems(-1));
        assertThrows(IllegalArgumentException.class, () -> builder.setGemRate(-0.1));
        assertThrows(IllegalArgumentException.class, () -> builder.setGemRate(1.1));
        assertThrows(NullPointerException.class, () -> builder.setRandom(null));
        assertThrows(NullPointerException.class, () -> builder.setLevel(null));

        assertDoesNotThrow(() -> builder.setGemRate(0));
        assertDoesNotThrow(() -> builder.setGemRate(1));
    }

    @Test
    @DisplayName("sets the hero with a valid number of lives")
    void testCreatesHero() {
        when(maze.getEntrance()).thenReturn(new Position(0, 0));

        SessionBuilder builder = new SessionBuilder();
        builder.setMaze(maze);

        assertDoesNotThrow(() -> builder.setHero(5));
    }

    @Test
    @DisplayName("requires a maze before setting the hero")
    void testHeroNeedMaze() {
        assertThrows(IllegalStateException.class, () -> new SessionBuilder().setHero(3));
    }

    @Test
    @DisplayName("checks the requirements before adding enemies")
    void testEnemyRequirements() {
        SessionBuilder builder = new SessionBuilder();

        assertThrows(IllegalStateException.class, () -> builder.addEnemies());

        builder.setMaze(maze);
        assertThrows(IllegalStateException.class, () -> builder.addEnemies());

        builder.setRandom(new SeededRandomSource(1));
        assertThrows(IllegalStateException.class, () -> builder.addEnemies());
    }

    @Test
    @DisplayName("builds a session after all required settings are provided")
    void testBuildsSession() {
        prepareMaze(5, 5);
        registerFactory();

        SessionBuilder builder = new SessionBuilder();

        assertThrows(IllegalStateException.class, () -> builder.build());

        builder.setPlayerName("Alex");
        builder.setMaze(maze);
        assertThrows(IllegalStateException.class, () -> builder.build());

        builder.setRandom(new SeededRandomSource(1));
        assertThrows(IllegalStateException.class, () -> builder.build());

        builder.setHero(3);
        assertThrows(IllegalStateException.class, () -> builder.build());

        builder.setLevel(Level.EASY);
        assertThrows(IllegalStateException.class, () -> builder.build());

        builder.addEnemies();

        GameSessionInt session = builder.build();

        assertNotNull(session);
        assertEquals(GameState.IN_PROGRESS, session.getState());
        assertEquals(Level.EASY, session.getLevel());
    }
}
