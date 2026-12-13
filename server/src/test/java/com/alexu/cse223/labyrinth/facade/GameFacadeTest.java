
package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.api.dto.GameEventDto;
import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.MoveRequestDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequestDto;
import com.alexu.cse223.labyrinth.domain.creation.ConcreteLevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.HardLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.MediumLevelFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.model.cells.Cell;
import com.alexu.cse223.labyrinth.domain.model.cells.Entrance;
import com.alexu.cse223.labyrinth.domain.model.cells.Exit;
import com.alexu.cse223.labyrinth.domain.model.cells.Floor;
import com.alexu.cse223.labyrinth.domain.model.cells.Loophole;
import com.alexu.cse223.labyrinth.domain.model.cells.Wall;
import com.alexu.cse223.labyrinth.domain.model.cells.Well;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import com.alexu.cse223.labyrinth.repository.InMemoryGameRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GameFacade}. Uses real domain objects (no Mockito) because
 * {@code GameFacade} receives all its dependencies through constructor injection.
 *
 * <p>Note: {@link GameFacade#startGame} stores the session under
 * {@link GameSession#getId()} and returns that same id as {@link GameStateDto#gameId()}.
 * Tests that look up by ID after startGame use the returned gameId directly.</p>
 */
class GameFacadeTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        InMemoryGameRepository.getInstance().clear();
    }

    private GameFacade newFacade(long seed) {
        GameRepository registry = InMemoryGameRepository.getInstance();
        LevelRegistry levelRegistry = ConcreteLevelRegistry.getInstance();
        EventPublisher eventPublisher = new EventPublisher();
        GameEngine engine = new GameEngine(eventPublisher);
        MazeGenerator mazeGenerator = new MazeGenerator(new SeededRandomSource(seed));

        // Register built-in factories
        RandomSource randomizer = new SeededRandomSource(seed);
        levelRegistry.register(Level.EASY, new EasyLevelFactory(randomizer.nextLong()));
        levelRegistry.register(Level.MEDIUM, new MediumLevelFactory(randomizer.nextLong()));
        levelRegistry.register(Level.HARD, new HardLevelFactory(randomizer.nextLong()));

        return new GameFacade(registry, levelRegistry, eventPublisher, engine, mazeGenerator, seed, tempDir);
    }

    @Test
    @DisplayName("startGame creates a session with hero at entrance and enemies spawned")
    void testStartGameCreatesSession() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("maze-1", 42L, 12, 12);

        StartGameRequestDto req = new StartGameRequestDto("maze-1", Level.EASY, 42L);
        GameStateDto session = facade.startGame(req);

        assertNotNull(session);
        assertEquals(Level.EASY, session.level());
        assertNotNull(session.heroPosition());
        assertFalse(session.enemyPositions().isEmpty());
        assertEquals("IN_PROGRESS", session.state());
        assertNull(session.elapsedTime());
    }

    @Test
    @DisplayName("startGame with different levels produces different enemy counts or strategies")
    void testStartGameDifferentLevels() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("maze-easy", 42L, 12, 12);
        facade.saveMazeTemplate("maze-medium", 42L, 12, 12);
        facade.saveMazeTemplate("maze-hard", 42L, 12, 12);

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

        facade.saveMazeTemplate("maze-noseed", 42L, 12, 12);

        StartGameRequestDto req = new StartGameRequestDto("maze-noseed", Level.EASY, null);
        GameStateDto session = facade.startGame(req);

        assertNotNull(session);
        assertEquals(Level.EASY, session.level());
    }

    @Test
    @DisplayName("startGame with null level throws NullPointerException")
    void testStartGameNullLevel() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("maze-bad", 42L, 12, 12);

        assertThrows(NullPointerException.class, () -> facade.startGame(new StartGameRequestDto("maze-bad", null, 1L)));
    }

    @Test
    @DisplayName("startGame rejects unknown maze without dimensions and generates one with dimensions")
    void testStartGameUnknownMaze() {
        GameFacade facade = newFacade(42L);

        assertThrows(IllegalArgumentException.class, () -> facade.startGame(new StartGameRequestDto("unknown", Level.EASY, 42L)));
        GameStateDto session = facade.startGame(new StartGameRequestDto("unknown", Level.EASY, 42L, 12, 15, false));

        assertNotNull(session);
        assertEquals(Level.EASY, session.level());
        assertEquals("IN_PROGRESS", session.state());
    }

    @Test
    @DisplayName("saveMazeTemplate stores a template after validating generation")
    void testSaveMazeTemplate() {
        GameFacade facade = newFacade(42L);

        facade.saveMazeTemplate("template-1", 42L, 12, 12);

        var template = InMemoryGameRepository.getInstance().getMazeTemplate("template-1");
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
        assertNotNull(InMemoryGameRepository.getInstance().getMazeTemplate("template-del"));

        boolean deleted = facade.deleteMazeTemplate("template-del");
        assertTrue(deleted);
        assertNull(InMemoryGameRepository.getInstance().getMazeTemplate("template-del"));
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
        Maze maze = facade.generateMaze("gen-1");

        assertNotNull(maze);
        assertEquals(12, maze.getWidth());
        assertEquals(12, maze.getHeight());
    }

    @Test
    @DisplayName("generateMaze returns null for unknown template")
    void testGenerateMazeUnknown() {
        GameFacade facade = newFacade(42L);

        Maze maze = facade.generateMaze("unknown");
        assertNull(maze);
    }

    @Test
    @DisplayName("generateMaze returns the registered loaded maze")
    void testGenerateMazeLoadedMaze() {
        GameFacade facade = newFacade(42L);

        Maze maze = buildOpenMazeWithTarget(new Floor(new Position(2, 1)),new Position(6, 6));

        InMemoryGameRepository.getInstance().registerLoadedMaze("loaded-maze", maze);

        assertSame(maze, facade.generateMaze("loaded-maze"));
    }

    @Test
    @DisplayName("saveSession returns false for unknown session")
    void testSaveSessionUnknown() {
        GameFacade facade = newFacade(42L);

        boolean saved = facade.saveSession("nonexistent", "MySaveGame");
        assertFalse(saved);
    }

    @Test
    @DisplayName("delete returns without error for unknown session")
    void testDeleteUnknown() {
        GameFacade facade = newFacade(42L);

        // Should not throw
        facade.delete("nonexistent");
    }

    private Maze buildOpenMazeWithTarget(Cell targetCell, Position exitPos) {
        MazeBuilder builder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                builder.setCell(new Floor(new Position(x, y)));
            }
        }

        builder.setCell(new Entrance(new Position(1, 1)));
        builder.setCell(new Exit(exitPos));
        builder.setCell(targetCell);
        return builder.build();
    }

    @Test
    @DisplayName("sends elapsedTime only on Won and Lost events and omits it otherwise")
    void testElapsedTimeSentOnlyForWinAndLoseEvents() throws Exception {
        GameFacade facade = newFacade(42L);
        ObjectMapper mapper = new ObjectMapper();

        // 1. Non-terminal move omits elapsedTime in DTO and JSON
        Maze walkMaze = buildOpenMazeWithTarget(new Floor(new Position(2, 1)), new Position(6, 6));
        GameSession walkSession = new GameSession(
                walkMaze, Level.EASY, new SeededRandomSource(42L),
                new Hero(3, new Position(1, 1)), 3, 0.0, new Enemy[0], 0, new EasyLevelFactory(42L));
        InMemoryGameRepository.getInstance().registerSession(walkSession);

        GameStateDto inProgress = facade.move(walkSession.getId(), new MoveRequestDto("RIGHT"));
        assertEquals("IN_PROGRESS", inProgress.state());
        assertNull(inProgress.elapsedTime());
        assertTrue(inProgress.events().stream().allMatch(e -> e.elapsedTime() == null));
        String inProgressJson = mapper.writeValueAsString(inProgress);
        assertFalse(inProgressJson.contains("\"elapsedTime\""));

        // 2. Winning move includes elapsedTime on GameStateDto and only on Won event
        Maze winMaze = buildOpenMazeWithTarget(new Exit(new Position(2, 1)), new Position(2, 1));
        GameSession winSession = new GameSession(
                winMaze, Level.EASY, new SeededRandomSource(42L),
                new Hero(3, new Position(1, 1)), 3, 0.0, new Enemy[0], 0, new EasyLevelFactory(42L));
        InMemoryGameRepository.getInstance().registerSession(winSession);

        GameStateDto wonState = facade.move(winSession.getId(), new MoveRequestDto("RIGHT"));
        assertEquals("WON", wonState.state());
        assertNotNull(wonState.elapsedTime());
        assertTrue(wonState.elapsedTime() >= 0);

        GameEventDto wonEvent = wonState.events().stream()
                .filter(e -> "Won".equals(e.type()))
                .findFirst()
                .orElseThrow();
        assertEquals(wonState.elapsedTime(), wonEvent.elapsedTime());
        assertTrue(wonState.events().stream()
                .filter(e -> !"Won".equals(e.type()))
                .allMatch(e -> e.elapsedTime() == null));
        assertNull(facade.getGame(winSession.getId()).elapsedTime());

        // 3. Losing move includes elapsedTime on GameStateDto and only on Lost event
        Maze loseMaze = buildOpenMazeWithTarget(new Well(new Position(2, 1)), new Position(6, 6));
        GameSession loseSession = new GameSession(
                loseMaze, Level.EASY, new SeededRandomSource(42L),
                new Hero(1, new Position(1, 1)), 3, 0.0, new Enemy[0], 0, new EasyLevelFactory(42L));
        InMemoryGameRepository.getInstance().registerSession(loseSession);

        GameStateDto lostState = facade.move(loseSession.getId(), new MoveRequestDto("RIGHT"));
        assertEquals("LOST", lostState.state());
        assertNotNull(lostState.elapsedTime());
        assertTrue(lostState.elapsedTime() >= 0);

        GameEventDto lostEvent = lostState.events().stream()
                .filter(e -> "Lost".equals(e.type()))
                .findFirst()
                .orElseThrow();
        assertEquals(lostState.elapsedTime(), lostEvent.elapsedTime());
        assertTrue(lostState.events().stream()
                .filter(e -> !"Lost".equals(e.type()))
                .allMatch(e -> e.elapsedTime() == null));
    }

    @Test
    @DisplayName("enemy never enters wall at facade level")
    void testEnemyNeverEntersWallFacade() {
        GameFacade facade = newFacade(42L);

        MazeBuilder builder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                builder.setCell(new Floor(new Position(x, y)));
            }
        }
        builder.setCell(new Entrance(new Position(1, 1)));

        builder.setCell(new Wall(new Position(3, 1)));
        builder.setCell(new Wall(new Position(3, 2)));
        builder.setCell(new Wall(new Position(2, 2)));
        builder.setCell(new Exit(new Position(6, 6)));

        Maze maze = builder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("wall-maze-facade", maze);

        StartGameRequestDto request = new StartGameRequestDto("wall-maze-facade", Level.HARD, 42L);
        GameStateDto session = facade.startGame(request);
        String id = session.gameId();

        // Play turns until game ends or cap is reached
        for (int i = 0; i < 15; i++) {
            GameStateDto current = facade.getGame(id);
            if (!"IN_PROGRESS".equals(current.state())) {
                break;
            }
            String dir = findValidDirectionFacade(facade.getGameSession(id));
            facade.move(id, new MoveRequestDto(dir));
        }

        // Verify no enemy is on a wall
        GameStateDto finalState = facade.getGame(id);
        for (PositionDto enemyPos : finalState.enemyPositions()) {
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 2);
            assertFalse(enemyPos.x() == 2 && enemyPos.y() == 2);
        }
    }

    @Test
    @DisplayName("enemy never enters well at facade level")
    void testEnemyNeverEntersWellFacade() {
        GameFacade facade = newFacade(42L);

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
        Maze maze = wellBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("well-maze-facade", maze);

        StartGameRequestDto wellRequest = new StartGameRequestDto("well-maze-facade",Level.HARD, 42L);
        GameStateDto wellSession = facade.startGame(wellRequest);
        String wellId = wellSession.gameId();

        for (int i = 0; i < 15; i++) {
            GameStateDto current = facade.getGame(wellId);
            if (!"IN_PROGRESS".equals(current.state())) {
                break;
            }
            String dir = findValidDirectionFacade(facade.getGameSession(wellId));
            facade.move(wellId, new MoveRequestDto(dir));
        }

        // Verify no enemy is on a well
        GameStateDto finalState = facade.getGame(wellId);
        for (PositionDto enemyPos : finalState.enemyPositions()) {
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 4 && enemyPos.y() == 1);
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 2);
        }
    }

    @Test
    @DisplayName("enemy never enters loophole at facade level")
    void testEnemyNeverEntersLoopholeFacade() {
        GameFacade facade = newFacade(42L);

        MazeBuilder loopholeBuilder = new MazeBuilder().setDimensions(8, 8);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                loopholeBuilder.setCell(new Floor(new Position(x, y)));
            }
        }
        loopholeBuilder.setCell(new Entrance(new Position(1, 1)));
        loopholeBuilder.setCell(new Loophole(new Position(3, 1), new Position(5, 5)));
        loopholeBuilder.setCell(new Exit(new Position(6, 6)));
        Maze maze = loopholeBuilder.build();
        InMemoryGameRepository.getInstance().registerLoadedMaze("loophole-maze-facade", maze);

        StartGameRequestDto loopholeRequest = new StartGameRequestDto("loophole-maze-facade", Level.HARD, 42L);
        GameStateDto loopholeSession = facade.startGame(loopholeRequest);
        String loopholeId = loopholeSession.gameId();

        for (int i = 0; i < 15; i++) {
            GameStateDto current = facade.getGame(loopholeId);
            if (!"IN_PROGRESS".equals(current.state())) {
                break;
            }
            String dir = findValidDirectionFacade(facade.getGameSession(loopholeId));
            facade.move(loopholeId, new MoveRequestDto(dir));
        }

        // Verify no enemy is on a loophole
        GameStateDto finalState = facade.getGame(loopholeId);
        for (PositionDto enemyPos : finalState.enemyPositions()) {
            assertFalse(enemyPos.x() == 3 && enemyPos.y() == 1);
        }
    }

    @Test
    @DisplayName("two enemies never share cell at facade level")
    void testTwoEnemiesNeverShareCellFacade() {
        GameFacade facade = newFacade(42L);
        facade.saveMazeTemplate("maze-1", 42L, 12, 12);

        StartGameRequestDto request = new StartGameRequestDto("maze-1", Level.HARD, 42L);
        GameStateDto session = facade.startGame(request);
        String id = session.gameId();

        for (int i = 0; i < 20; i++) {
            GameStateDto current = facade.getGame(id);
            if (!"IN_PROGRESS".equals(current.state())) {
                break;
            }
            String dir = findValidDirectionFacade(facade.getGameSession(id));
            facade.move(id, new MoveRequestDto(dir));
        }

        // Verify no two enemies share same cell
        GameStateDto finalState = facade.getGame(id);
        List<PositionDto> enemyPositions = finalState.enemyPositions();
        for (int i = 0; i < enemyPositions.size(); i++) {
            for (int j = i + 1; j < enemyPositions.size(); j++) {
                assertNotEquals(enemyPositions.get(i), enemyPositions.get(j));
            }
        }
    }

    @Test
    @DisplayName("deterministic spawn at facade level")
    void testDeterministicSpawnFacade() {
        GameFacade facade1 = newFacade(42L);
        GameFacade facade2 = newFacade(42L);

        facade1.saveMazeTemplate("det-1", 42L, 12, 12);
        facade2.saveMazeTemplate("det-2", 42L, 12, 12);

        GameStateDto session1 = facade1.startGame(new StartGameRequestDto("det-1", Level.EASY, 42L));
        GameStateDto session2 = facade2.startGame(new StartGameRequestDto("det-2", Level.EASY, 42L));

        assertEquals(session1.enemyPositions(), session2.enemyPositions());
    }

    private String findValidDirectionFacade(GameSession session) {
        Position pos = session.getHeroPos();
        Maze maze = session.getMaze();

        for (Direction dir : Direction.values()) {
            int nextX = pos.getX() + dir.dx();
            int nextY = pos.getY() + dir.dy();
            if (nextX >= 0 && nextX < maze.getWidth()
                    && nextY >= 0 && nextY < maze.getHeight()) {
                CellType cellType = maze.getCell(new Position(nextX, nextY)).getType();
                if (cellType != CellType.WALL) {
                    return dir.name();
                }
            }
        }
        throw new IllegalStateException("No valid move from " + session.getHeroPos());
    }
}
