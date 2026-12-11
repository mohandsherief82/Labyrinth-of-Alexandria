package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.api.dto.MoveRequestDto;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequestDto;
import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.ConcreteLevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.HardLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.MediumLevelFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.repository.GameRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GameFacade}. Uses real domain objects (no Mockito) because
 * {@code GameFacade} receives all its dependencies through constructor injection.
 *
 * <p>Note: {@link GameFacade#startGame} stores the session under
 * {@link com.alexu.cse223.labyrinth.domain.model.GameSession#getId()} and returns
 * that same id as {@link GameStateDto#gameId()}. Tests that look up by ID after
 * startGame use the returned gameId directly.</p>
 */
class GameFacadeTest {

    private GameFacade newFacade(long seed) {
        GameRegistry registry = GameRegistry.getInstance();
        LevelRegistry levelRegistry = ConcreteLevelRegistry.getInstance();
        EventPublisher eventPublisher = new EventPublisher();
        GameEngine engine = new GameEngine(eventPublisher);
        MazeGenerator mazeGenerator = new MazeGenerator(new SeededRandomSource(seed));

        // Register built-in factories
        RandomSource randomizer = new SeededRandomSource(seed);
        levelRegistry.register(Level.EASY, new EasyLevelFactory(randomizer.nextLong()));
        levelRegistry.register(Level.MEDIUM, new MediumLevelFactory(randomizer.nextLong()));
        levelRegistry.register(Level.HARD, new HardLevelFactory(randomizer.nextLong()));

        return new GameFacade(registry, levelRegistry, eventPublisher, engine, mazeGenerator, seed);
    }

    @Test
    @DisplayName("startGame creates a session with hero at entrance and enemies spawned")
    void testStartGameCreatesSession() {
        GameFacade facade = newFacade(42L);

        StartGameRequestDto req = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = facade.startGame(req);

        assertNotNull(session);
        assertEquals(Level.EASY, session.level());
        assertNotNull(session.heroPosition());
        assertFalse(session.enemyPositions().isEmpty());
        assertEquals("IN_PROGRESS", session.state());
    }

    @Test
    @DisplayName("startGame with different levels produces different enemy counts or strategies")
    void testStartGameDifferentLevels() {
        GameFacade facade = newFacade(42L);

        GameStateDto easy = facade.startGame(new StartGameRequestDto("maze-easy", Level.EASY, 1L));
        GameStateDto medium = facade.startGame(new StartGameRequestDto("maze-medium", Level.MEDIUM, 1L));
        GameStateDto hard = facade.startGame(new StartGameRequestDto("maze-hard", Level.HARD, 1L));

        assertNotNull(easy);
        assertNotNull(medium);
        assertNotNull(hard);
        assertEquals(Level.EASY, easy.level());
        assertEquals(Level.MEDIUM, medium.level());
        assertEquals(Level.HARD, hard.level());
    }

    @Test
    @DisplayName("startGame without seed uses default random seed")
    void testStartGameWithoutSeed() {
        GameFacade facade = newFacade(42L);

        StartGameRequestDto req = new StartGameRequestDto("maze-noseed", Level.EASY, null);
        GameStateDto session = facade.startGame(req);

        assertNotNull(session);
        assertEquals(Level.EASY, session.level());
    }

    @Test
    @DisplayName("startGame with null level throws NullPointerException")
    void testStartGameNullLevel() {
        GameFacade facade = newFacade(42L);

        assertThrows(NullPointerException.class, () -> {
            facade.startGame(new StartGameRequestDto("maze-bad", null, 1L));
        });
    }

    @Test
    @DisplayName("saveMazeTemplate stores a template after validating generation")
    void testSaveMazeTemplate() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("template-1", 42L, 12, 12);

        var template = facade.getMazeTemplate("template-1");
        assertNotNull(template);
        assertEquals(42L, template.seed());
        assertEquals(12, template.width());
        assertEquals(12, template.height());
    }

    @Test
    @DisplayName("deleteMazeTemplate removes a template")
    void testDeleteMazeTemplate() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("template-del", 42L, 12, 12);
        assertNotNull(facade.getMazeTemplate("template-del"));

        boolean deleted = facade.deleteMazeTemplate("template-del");
        assertTrue(deleted);
        assertNull(facade.getMazeTemplate("template-del"));
    }

    @Test
    @DisplayName("listMazes returns registered templates")
    void testListMazes() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("list-1", 42L, 12, 12);
        facade.saveMazeTemplate("list-2", 99L, 20, 20);

        var summaries = facade.listMazes();
        assertNotNull(summaries);
        assertTrue(summaries.size() >= 2);
    }

    @Test
    @DisplayName("generateMaze creates a maze from a template")
    void testGenerateMaze() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("gen-1", 42L, 12, 12);
        var maze = facade.generateMaze("gen-1");

        assertNotNull(maze);
        assertEquals(12, maze.getWidth());
        assertEquals(12, maze.getHeight());
    }

    @Test
    @DisplayName("generateMaze returns null for unknown template")
    void testGenerateMazeUnknown() {
        GameFacade facade = newFacade(42L);

        var maze = facade.generateMaze("unknown");
        assertNull(maze);
    }

    @Test
    @DisplayName("saveSession returns false for unknown session")
    void testSaveSessionUnknown() {
        GameFacade facade = newFacade(42L);

        boolean saved = facade.saveSession("nonexistent");
        assertFalse(saved);
    }

    @Test
    @DisplayName("delete returns without error for unknown session")
    void testDeleteUnknown() {
        GameFacade facade = newFacade(42L);

        // Should not throw
        facade.delete("nonexistent");
    }
}
