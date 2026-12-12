package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.*;
import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.ConcreteLevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.HardLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.MediumLevelFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.model.cells.Entrance;
import com.alexu.cse223.labyrinth.domain.model.cells.Exit;
import com.alexu.cse223.labyrinth.domain.model.cells.Floor;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import com.alexu.cse223.labyrinth.repository.InMemoryGameRepository;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GameController}. Uses real domain objects (no Mockito) because
 * {@link GameFacade} creates its own dependencies internally.
 */
class GameControllerTest {

    @TempDir
    Path tempDir;

    private GameFacade newFacade(long seed) {
        GameRepository registry = InMemoryGameRepository.getInstance();
        LevelRegistry levelRegistry = ConcreteLevelRegistry.getInstance();
        EventPublisher eventPublisher = new EventPublisher();
        GameEngine engine = new GameEngine(eventPublisher);
        MazeGenerator mazeGenerator = new MazeGenerator(new SeededRandomSource(seed));

        RandomSource randomizer = new SeededRandomSource(seed);
        levelRegistry.register(Level.EASY, new EasyLevelFactory(randomizer.nextLong()));
        levelRegistry.register(Level.MEDIUM, new MediumLevelFactory(randomizer.nextLong()));
        levelRegistry.register(Level.HARD, new HardLevelFactory(randomizer.nextLong()));

        return new GameFacade(registry, levelRegistry, eventPublisher, engine, mazeGenerator, seed, tempDir);
    }

    private String findValidDirection(GameStateDto session) {
        int x = session.heroPosition().x();
        int y = session.heroPosition().y();

        for (Direction direction : Direction.values()) {
            int nextX = x + direction.dx();
            int nextY = y + direction.dy();

            if (nextX >= 0 && nextX < session.width()
                    && nextY >= 0 && nextY < session.height()
                    && !session.cells()[nextY][nextX].equals("WALL")) {
                return direction.name();
            }
        }

        throw new IllegalStateException("No valid move from the entrance");
    }

    private GameController newController(long seed) {
        InMemoryGameRepository.getInstance().clear();

        GameFacade facade = newFacade(seed);
        facade.saveMazeTemplate("maze-1", seed, 12, 12);

        return new GameController(facade);
    }

    @Test
    @DisplayName("GET /api/mazes returns list of maze templates")
    void testListMazes() {
        GameController controller = newController(42L);

        ResponseEntity<List<MazeSummaryDto>> response = controller.listMazes();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("POST /api/mazes/templates saves a template")
    void testSaveMazeTemplate() {
        GameController controller = newController(42L);

        MazeTemplateRequest request = new MazeTemplateRequest("template-1", 42L, 12, 12);
        ResponseEntity<Void> response = controller.saveMazeTemplate(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("DELETE /api/mazes/templates/{id} deletes a template")
    void testDeleteMazeTemplate() {
        GameController controller = newController(42L);
        controller.saveMazeTemplate(new MazeTemplateRequest("template-del", 42L, 12, 12));

        ResponseEntity<Boolean> response = controller.deleteMazeTemplate("template-del");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
    }

    @Test
    @DisplayName("POST /api/games starts a new game")
    void testStartGame() {
        GameController controller = newController(42L);

        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        ResponseEntity<GameStateDto> response = controller.startGame(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(Level.EASY, response.getBody().level());
        assertNotNull(response.getBody().heroPosition());
    }

    @Test
    @DisplayName("GET /api/games/{id} returns game state")
    void testGetGame() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        ResponseEntity<GameStateDto> response = controller.getGame(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(id, response.getBody().gameId());
    }

    @Test
    @DisplayName("GET /api/games/{id} returns 404 for unknown session")
    void testGetGameNotFound() {
        GameController controller = newController(42L);

        ResponseEntity<GameStateDto> response = controller.getGame("nonexistent");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves plays a turn")
    void testMove() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        MoveRequestDto moveRequest = new MoveRequestDto(findValidDirection(session));
        ResponseEntity<GameStateDto> response = controller.move(id, moveRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().elapsedTime());
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves returns 404 for unknown session")
    void testMoveNotFound() {
        GameController controller = newController(42L);

        MoveRequestDto moveRequest = new MoveRequestDto("RIGHT");
        ResponseEntity<GameStateDto> response = controller.move("nonexistent", moveRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/games/{id}/hud returns HUD data")
    void testGetHud() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        ResponseEntity<HudDto> response = controller.getHud(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().lives());
    }

    @Test
    @DisplayName("GET /api/games/{id}/hud returns 404 for unknown session")
    void testGetHudNotFound() {
        GameController controller = newController(42L);

        ResponseEntity<HudDto> response = controller.getHud("nonexistent");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("POST /api/games/{id}/restart resets the game")
    void testRestart() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        ResponseEntity<GameStateDto> response = controller.restart(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("IN_PROGRESS", response.getBody().state());
    }

    @Test
    @DisplayName("POST /api/games/{id}/save saves a session")
    void testSaveSession() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        SaveGameRequest saveRequest = new SaveGameRequest("MySaveGame");
        ResponseEntity<Boolean> response = controller.saveSession(id, saveRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
    }

    @Test
    @DisplayName("GET /api/games/saved lists saved sessions")
    void testGetSavedSessions() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        controller.saveSession(id, new SaveGameRequest("MySaveGame"));

        ResponseEntity<Map<String, GameFacade.SavedSessionInfo>> response = controller.getSavedSessions();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("MySaveGame"));
    }

    @Test
    @DisplayName("DELETE /api/games/{id} deletes a session")
    void testDeleteGame() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        ResponseEntity<Void> response = controller.delete(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(controller.getGame(id).getBody());
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves returns elapsedTime when game is won")
    void testMoveReturnsElapsedTimeOnWin() {
        GameController controller = newController(42L);
        MazeBuilder builder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                builder.setCell(new Floor(new Position(x, y)));
            }
        }
        builder.setCell(new Entrance(new Position(1, 1)));
        builder.setCell(new Exit(new Position(2, 1)));
        Maze maze = builder.build();

        GameSession session = new GameSession(
                maze, Level.EASY, new SeededRandomSource(42L),
                new Hero(3, new Position(1, 1)), 3, 0.0, new Enemy[0], 0, new EasyLevelFactory(42L));
        InMemoryGameRepository.getInstance().registerSession(session);

        ResponseEntity<GameStateDto> response = controller.move(session.getId(), new MoveRequestDto("RIGHT"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("WON", response.getBody().state());
        assertNotNull(response.getBody().elapsedTime());
        assertTrue(response.getBody().elapsedTime() >= 0);
        assertTrue(response.getBody().events().stream()
                .anyMatch(e -> "Won".equals(e.type()) && e.elapsedTime() != null));
    }
}
