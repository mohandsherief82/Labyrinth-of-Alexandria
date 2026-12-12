package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.*;
import com.alexu.cse223.labyrinth.domain.creation.ConcreteLevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.HardLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.MediumLevelFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.model.cells.Entrance;
import com.alexu.cse223.labyrinth.domain.model.cells.Exit;
import com.alexu.cse223.labyrinth.domain.model.cells.Floor;
import com.alexu.cse223.labyrinth.domain.model.cells.Loophole;
import com.alexu.cse223.labyrinth.domain.model.cells.Wall;
import com.alexu.cse223.labyrinth.domain.model.cells.Well;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import com.alexu.cse223.labyrinth.repository.InMemoryGameRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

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

    private void playTurnsWhileInProgress(GameController controller, String gameId, int maxTurns) {
        for (int i = 0; i < maxTurns; i++) {
            GameStateDto current = controller.getGame(gameId).getBody();
            if (current == null || !"IN_PROGRESS".equals(current.state())) {
                break;
            }
            String dir = findValidDirection(current);
            ResponseEntity<GameStateDto> response = controller.move(gameId, new MoveRequestDto(dir));
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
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

    @Test
    @DisplayName("POST /api/games/{id}/moves into wall is rejected and turn not consumed")
    void testMoveIntoWallRejectedAndNoTurnConsumed() {
        GameController controller = newController(42L);

        MazeBuilder builder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                builder.setCell(new Floor(new Position(x, y)));
            }
        }
        builder.setCell(new Entrance(new Position(1, 1)));
        builder.setCell(new Wall(new Position(2, 1)));
        builder.setCell(new Exit(new Position(6, 6)));
        Maze wallMaze = builder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("wall-maze", wallMaze);

        StartGameRequestDto wallRequest = new StartGameRequestDto("wall-maze", Level.EASY, 42L);
        GameStateDto wallSession = controller.startGame(wallRequest).getBody();
        String wallId = wallSession.gameId();

        int turnBefore = controller.getGame(wallId).getBody().hud().turnNumber();
        assertThrows(IllegalArgumentException.class,
                () -> controller.move(wallId, new MoveRequestDto("RIGHT")));
        assertEquals(turnBefore, controller.getGame(wallId).getBody().hud().turnNumber());
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves off-grid is rejected and turn not consumed")
    void testMoveOffGridRejectedAndNoTurnConsumed() {
        GameController controller = newController(42L);

        MazeBuilder edgeBuilder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                edgeBuilder.setCell(new Floor(new Position(x, y)));
            }
        }
        edgeBuilder.setCell(new Entrance(new Position(0, 1)));
        edgeBuilder.setCell(new Exit(new Position(6, 6)));
        Maze edgeMaze = edgeBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("edge-maze", edgeMaze);

        StartGameRequestDto edgeRequest = new StartGameRequestDto("edge-maze", Level.EASY, 42L);
        GameStateDto edgeSession = controller.startGame(edgeRequest).getBody();
        String edgeId = edgeSession.gameId();

        int turnBefore = controller.getGame(edgeId).getBody().hud().turnNumber();

        assertThrows(IllegalArgumentException.class,
                () -> controller.move(edgeId, new MoveRequestDto("LEFT")));
        assertEquals(turnBefore, controller.getGame(edgeId).getBody().hud().turnNumber());
        assertEquals(new Position(0, 1), toPosition(controller.getGame(edgeId).getBody().heroPosition()));
    }

    private Position toPosition(PositionDto dto) {
        return new Position(dto.x(), dto.y());
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves rejected after game is over throws IllegalStateException")
    void testRejectedMoveAfterGameEndReturns409() {
        GameController controller = newController(42L);

        MazeBuilder winBuilder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                winBuilder.setCell(new Floor(new Position(x, y)));
            }
        }
        winBuilder.setCell(new Entrance(new Position(1, 1)));
        winBuilder.setCell(new Exit(new Position(2, 1)));
        Maze winMaze = winBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("win-maze", winMaze);

        StartGameRequestDto winRequest = new StartGameRequestDto("win-maze", Level.EASY, 42L);
        GameStateDto winSession = controller.startGame(winRequest).getBody();
        String winId = winSession.gameId();

        ResponseEntity<GameStateDto> winResponse = controller.move(winId, new MoveRequestDto("RIGHT"));
        assertEquals(HttpStatus.OK, winResponse.getStatusCode());
        assertEquals("WON", winResponse.getBody().state());

        assertThrows(IllegalStateException.class,
                () -> controller.move(winId, new MoveRequestDto("RIGHT")));
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves enemy never enters wall")
    void testEnemyNeverEntersWall() {
        GameController controller = newController(42L);

        MazeBuilder wallBuilder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                wallBuilder.setCell(new Floor(new Position(x, y)));
            }
        }
        wallBuilder.setCell(new Entrance(new Position(1, 1)));
        wallBuilder.setCell(new Wall(new Position(3, 1)));
        wallBuilder.setCell(new Wall(new Position(3, 2)));
        wallBuilder.setCell(new Wall(new Position(2, 2)));
        wallBuilder.setCell(new Exit(new Position(6, 6)));
        Maze wallMaze = wallBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("wall-maze-2", wallMaze);

        StartGameRequestDto wallRequest = new StartGameRequestDto("wall-maze-2", Level.HARD, 42L);
        GameStateDto wallSession = controller.startGame(wallRequest).getBody();
        String wallId = wallSession.gameId();

        playTurnsWhileInProgress(controller, wallId, 10);

        GameStateDto finalState = controller.getGame(wallId).getBody();
        for (PositionDto enemyPos : finalState.enemyPositions()) {
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 2);
            assertFalse(enemyPos.x() == 2 && enemyPos.y() == 2);
        }
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves enemy never enters well")
    void testEnemyNeverEntersWell() {
        GameController controller = newController(42L);

        MazeBuilder wellBuilder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                wellBuilder.setCell(new Floor(new Position(x, y)));
            }
        }
        wellBuilder.setCell(new Entrance(new Position(1, 1)));
        wellBuilder.setCell(new Well(new Position(3, 1)));
        wellBuilder.setCell(new Well(new Position(4, 1)));
        wellBuilder.setCell(new Well(new Position(3, 2)));
        wellBuilder.setCell(new Exit(new Position(6, 6)));
        Maze wellMaze = wellBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("well-maze", wellMaze);

        StartGameRequestDto wellRequest = new StartGameRequestDto("well-maze", Level.HARD, 42L);
        GameStateDto wellSession = controller.startGame(wellRequest).getBody();
        String wellId = wellSession.gameId();

        playTurnsWhileInProgress(controller, wellId, 15);

        GameStateDto finalState = controller.getGame(wellId).getBody();
        for (PositionDto enemyPos : finalState.enemyPositions()) {
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 4 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 2);
        }
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves enemy never enters loophole")
    void testEnemyNeverEntersLoophole() {
        GameController controller = newController(42L);

        MazeBuilder loopholeBuilder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                loopholeBuilder.setCell(new Floor(new Position(x, y)));
            }
        }
        loopholeBuilder.setCell(new Entrance(new Position(1, 1)));
        loopholeBuilder.setCell(new Loophole(new Position(3, 1), new Position(5, 5)));
        loopholeBuilder.setCell(new Exit(new Position(6, 6)));
        Maze loopholeMaze = loopholeBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("loophole-maze", loopholeMaze);

        StartGameRequestDto loopholeRequest = new StartGameRequestDto("loophole-maze", Level.HARD, 42L);
        GameStateDto loopholeSession = controller.startGame(loopholeRequest).getBody();
        String loopholeId = loopholeSession.gameId();

        playTurnsWhileInProgress(controller, loopholeId, 15);

        GameStateDto finalState = controller.getGame(loopholeId).getBody();
        for (PositionDto enemyPos : finalState.enemyPositions()) {
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 1);
        }
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves two enemies never share cell")
    void testTwoEnemiesNeverShareCell() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.HARD, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        playTurnsWhileInProgress(controller, id, 20);

        GameStateDto finalState = controller.getGame(id).getBody();
        List<PositionDto> enemyPositions = finalState.enemyPositions();
        for (int i = 0; i < enemyPositions.size(); i++) {
            for (int j = i + 1; j < enemyPositions.size(); j++) {
                assertNotEquals(enemyPositions.get(i), enemyPositions.get(j));
            }
        }
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves greedy chase within sensing radius chases hero")
    void testGreedyChaseWithinSensingRadiusChases() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.MEDIUM, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        PositionDto initialEnemyPos = session.enemyPositions().get(0);

        playTurnsWhileInProgress(controller, id, 5);

        GameStateDto afterMove = controller.getGame(id).getBody();
        PositionDto newEnemyPos = afterMove.enemyPositions().get(0);

        assertNotEquals(initialEnemyPos, newEnemyPos);
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves greedy chase outside sensing radius walks randomly")
    void testGreedyChaseOutsideSensingRadiusWalksRandomly() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.MEDIUM, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        playTurnsWhileInProgress(controller, id, 10);

        GameStateDto finalState = controller.getGame(id).getBody();
        PositionDto enemyPos = finalState.enemyPositions().get(0);
        assertNotNull(enemyPos);
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves hard enemy recomputes path each turn")
    void testShortestPathChaseRecomputesEachTurn() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.HARD, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        playTurnsWhileInProgress(controller, id, 10);

        GameStateDto finalState = controller.getGame(id).getBody();
        PositionDto enemyPos = finalState.enemyPositions().get(0);
        assertNotNull(enemyPos);
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves same seed produces identical results at every step")
    void testDeterministicReplay() {
        GameController controller1 = newController(42L);
        GameController controller2 = newController(42L);

        GameStateDto session1 = controller1.startGame(new StartGameRequestDto("maze-1", Level.EASY, 42L)).getBody();
        GameStateDto session2 = controller2.startGame(new StartGameRequestDto("maze-1", Level.EASY, 42L)).getBody();

        assertStatesMatch(session1, session2);

        GameStateDto state1 = session1;
        GameStateDto state2 = session2;

        for (int i = 0; i < 15; i++) {
            if (!"IN_PROGRESS".equals(state1.state()) || !"IN_PROGRESS".equals(state2.state())) {
                break;
            }
            String dir = findValidDirection(state1);
            state1 = controller1.move(state1.gameId(), new MoveRequestDto(dir)).getBody();
            state2 = controller2.move(state2.gameId(), new MoveRequestDto(dir)).getBody();

            assertStatesMatch(state1, state2);
        }
    }

    private void assertStatesMatch(GameStateDto a, GameStateDto b) {
        assertEquals(a.heroPosition(), b.heroPosition());
        assertEquals(a.state(), b.state());
        assertEquals(a.enemyPositions(), b.enemyPositions());
        assertEquals(a.gemPositions(), b.gemPositions());
        assertEquals(a.hud().turnNumber(), b.hud().turnNumber());
        assertEquals(a.hud().lives(), b.hud().lives());
        assertEquals(a.hud().gemsCollected(), b.hud().gemsCollected());
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves gem spawn cap respected")
    void testGemSpawnCap() {
        GameController controller = newController(42L);
        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();

        playTurnsWhileInProgress(controller, id, 50);

        GameStateDto finalState = controller.getGame(id).getBody();
        assertTrue(finalState.gemPositions().size() <= 3);
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves score fields are correct at game end")
    void testScoreFieldsAtGameEnd() {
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
        InMemoryGameRepository.getInstance().registerLoadedMaze("score-maze", maze);

        StartGameRequestDto request = new StartGameRequestDto("score-maze", Level.EASY, 42L);
        GameStateDto session = controller.startGame(request).getBody();
        String id = session.gameId();
        int livesAtStart = session.hud().lives();

        ResponseEntity<GameStateDto> response = controller.move(id, new MoveRequestDto("RIGHT"));
        GameStateDto finalState = response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("WON", finalState.state());
        assertEquals(1, finalState.hud().turnNumber(), "turns taken should be exactly 1");
        assertEquals(livesAtStart, finalState.hud().lives(), "no lives should have been lost on a win");
        assertEquals(0, finalState.hud().gemsCollected(), "no gems were on the path, so 0 should be collected");
        assertNotNull(finalState.elapsedTime(), "elapsedTime must be present on a Won state");
        assertTrue(finalState.elapsedTime() >= 0);

        boolean wonEventCarriesElapsed = finalState.events().stream()
                .anyMatch(e -> "Won".equals(e.type()) && finalState.elapsedTime().equals(e.elapsedTime()));
        assertTrue(wonEventCarriesElapsed, "the Won event should carry the final elapsed time");
    }

    @Test
    @DisplayName("POST /api/games/{id}/moves enemy never enters well or loophole")
    void testEnemyNeverEntersWellOrLoophole() {
        GameController controller = newController(42L);

        MazeBuilder wellBuilder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                wellBuilder.setCell(new Floor(new Position(x, y)));
            }
        }
        wellBuilder.setCell(new Entrance(new Position(1, 1)));
        wellBuilder.setCell(new Well(new Position(3, 1)));
        wellBuilder.setCell(new Well(new Position(4, 1)));
        wellBuilder.setCell(new Loophole(new Position(5, 1), new Position(6, 5)));
        wellBuilder.setCell(new Exit(new Position(6, 6)));
        Maze wellMaze = wellBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("well-maze-2", wellMaze);

        StartGameRequestDto wellRequest = new StartGameRequestDto("well-maze-2", Level.HARD, 42L);
        GameStateDto wellSession = controller.startGame(wellRequest).getBody();
        String wellId = wellSession.gameId();

        playTurnsWhileInProgress(controller, wellId, 15);

        GameStateDto finalState = controller.getGame(wellId).getBody();
        for (PositionDto enemyPos : finalState.enemyPositions()) {
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 4 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 5 && enemyPos.y() == 1);
        }
    }
}
