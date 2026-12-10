package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.api.dto.MoveRequestDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequestDto;
import com.alexu.cse223.labyrinth.domain.creation.GameSessionBuilder;
import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.ConcreteLevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.HardLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.MediumLevelFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.Event;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.repository.GameRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application facade serving as the single entry point from the REST layer into the game domain.
 * Coordinates session lifecycle, turn execution, and HUD/DTO projection so controllers never
 * interact directly with the engine, maze, or event bus.
 *
 * <p>The facade creates and owns its dependencies ({@link GameEngine}, {@link EventPublisher},
 * {@link MazeGenerator}, per-session {@link HudProjector}) and looks up shared singletons
 * ({@link GameRegistry}, {@link ConcreteLevelRegistry}). This keeps the REST layer thin and the
 * domain free of Spring imports.</p>
 */
@Service
public class GameFacade {

    private final GameRegistry registry = GameRegistry.getInstance();
    private final LevelRegistry levelRegistry = ConcreteLevelRegistry.getInstance();

    private final EventPublisher eventPublisher = new EventPublisher();

    private final GameEngine engine = new GameEngine(eventPublisher);

    private final Map<String, HudProjector> hudProjectors = new ConcurrentHashMap<>();

    /**
     * Constructs the facade and registers the built-in difficulty factories
     * with the level registry. A fourth level can be added later without
     * touching this class — only a new factory and a registration call.
     */
    public GameFacade(long seed) {
        RandomSource randomizer = new SeededRandomSource(seed);

        this.levelRegistry.register(Level.EASY, new EasyLevelFactory(randomizer.nextLong()));
        this.levelRegistry.register(Level.MEDIUM, new MediumLevelFactory(randomizer.nextLong()));
        this.levelRegistry.register(Level.HARD, new HardLevelFactory(randomizer.nextLong()));
    }

    /**
     * Returns summary metadata for all mazes currently registered in the catalogue.
     *
     * @return list of available {@link MazeSummaryDto} entries; never {@code null}
     */
    public List<MazeSummaryDto> listMazes() {
        List<MazeSummaryDto> summaries = new ArrayList<>();

        for (String id : this.registry.getMazeIds()) {
            Maze maze = this.registry.getMaze(id);

            summaries.add(
                    new MazeSummaryDto(
                            id,
                            maze.getWidth(),
                            maze.getHeight(),
                            (maze.getExits()).size(),
                            (maze.getLoopholePairs()).size()
                    )
            );
        }

        return summaries;
    }

    /**
     * Registers a generated maze in the catalogue so it can be selected when
     * starting a game.
     *
     * @param id   unique maze identifier
     * @param maze the maze to register
     */
    public void registerMaze(String id, Maze maze) {
        // TODO: Needs to change what it is saved
        this.registry.registerMaze(id, maze);
    }

    /**
     * Initializes and registers a new game session using the requested maze and difficulty level.
     * Generates a maze procedurally if none is registered for the given maze id.
     *
     * @param req start-game parameters including maze ID, difficulty level, and optional seed
     * @return the newly created {@link GameStateDto} positioned at the maze entrance
     */
    public GameStateDto startGame(StartGameRequestDto req) {
        Objects.requireNonNull(req, "request must not be null");
        Objects.requireNonNull(req.level(), "level must not be null");

        String id = UUID.randomUUID().toString();
        long seed = req.seed() != null ? req.seed() : 42L;

        // Obtain or generate the maze
        Maze maze = this.registry.getMaze(req.mazeId());
        if (maze == null) {
            maze = new MazeGenerator(new SeededRandomSource(seed)).generate(12, 12);

            this.registry.registerMaze(req.mazeId(), maze);
        }

        // Create hero at the maze entrance
        Hero hero = new Hero(3, maze.getEntrance());

        // Look up the factory for this difficulty level
        LevelContentFactory factory = this.levelRegistry.getFactory(req.level());
        if (factory == null) {
            throw new IllegalArgumentException("No factory registered for level: " + req.level());
        }

        // Build the session via the builder
        GameSession session = new GameSessionBuilder(
                req.level(),
                new SeededRandomSource(seed),
                hero
        )       .setMaze(maze)
                .factory(factory)
                .setEnemyCount(2)
                .setMaxGems(3)
                .setGemRate(0.15)
                .addEnemies()
                .build();

        // Register the session and create its HUD projector
        this.registry.registerSession(session);
        HudProjector projector = new HudProjector();

        projector.setLives(hero.getLives());
        projector.setPosition(hero.getPosition().getX(), hero.getPosition().getY());
        projector.setCompassBearing(bearingToNearestExit(maze, hero.getPosition()));

        this.hudProjectors.put(id, projector);

        // Subscribe the projector to game events
        this.eventPublisher.subscribe(projector);

        return toGameStateDto(session, id, List.of());
    }

    /**
     * Fetches the current state snapshot of a registered game session.
     *
     * @param id unique id of the game session
     * @return the {@link GameStateDto} for {@code id}, or {@code null} if not found
     */
    public GameStateDto getGame(String id) {
        Objects.requireNonNull(id, "id must not be null");
        GameSession session = this.registry.getSession(id);

        if (session == null) {
            return null;
        }

        return this.toGameStateDto(session, id, List.of());
    }

    /**
     * Applies one hero movement step in the specified direction and returns the resulting game state.
     *
     * @param id   unique id of the active game session
     * @param req  movement payload containing the cardinal direction
     * @return updated {@link GameStateDto} reflecting the hero's new position and emitted turn events
     */
    public GameStateDto move(String id, MoveRequestDto req) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(req, "request must not be null");

        GameSession session = this.registry.getSession(id);
        if (session == null) {
            return null;
        }

        Direction dir = this.parseDirection(req.direction());
        List<Event> events = this.engine.playTurn(session, dir);

        // Notify the HUD projector of all events from this turn
        HudProjector projector = this.hudProjectors.get(id);
        if (projector != null) {
            for (Event event : events) {
                projector.onEvent(event);
            }

            // Update position from the session after the turn
            Position heroPos = session.getHeroPos();
            projector.setPosition(heroPos.getX(), heroPos.getY());
        }

        List<String> eventNames = new ArrayList<>();
        for (Event event : events) {
            eventNames.add(event.getClass().getSimpleName());
        }

        return this.toGameStateDto(session, id, eventNames);
    }

    /**
     * Retrieves the latest HUD projection for the specified game session.
     *
     * @param id unique id of the game session
     * @return the session's current {@link HudDto}, or {@code null} if not found
     */
    public HudDto getHud(String id) {
        Objects.requireNonNull(id, "id must not be null");
        HudProjector projector = this.hudProjectors.get(id);

        if (projector == null) {
            return null;
        }

        return projector.toDto();
    }

    /**
     * Resets an existing game session back to the entrance with initial lives and empty turn events.
     *
     * @param id unique id of the game session to restart
     * @return the reset {@link GameStateDto}, or {@code null} if not found
     */
    public GameStateDto restart(String id) {
        Objects.requireNonNull(id, "id must not be null");

        GameSession session = this.registry.getSession(id);

        if (session == null) {
            return null;
        }

        Position entrance = session.getMaze().getEntrance();
        session.getHero().teleport(entrance);

        HudProjector projector = this.hudProjectors.get(id);
        if (projector != null) {
            projector.setLives(3);
            projector.setPosition(entrance.getX(), entrance.getY());
            projector.setCompassBearing(this.bearingToNearestExit(session.getMaze(), entrance));
        }

        return this.toGameStateDto(session, id, List.of("GameRestarted"));
    }

    /**
     * Removes a game session and its HUD projector from active storage.
     *
     * @param id unique id of the game session to delete
     */
    public void delete(String id) {
        Objects.requireNonNull(id, "id must not be null");

        this.registry.removeSession(id);

        this.hudProjectors.remove(id);
    }

    private Direction parseDirection(String direction) {
        Objects.requireNonNull(direction, "direction must not be null");

        return switch (direction.toUpperCase()) {
            case "UP" -> Direction.UP;
            case "DOWN" -> Direction.DOWN;
            case "LEFT" -> Direction.LEFT;
            case "RIGHT" -> Direction.RIGHT;
            default -> throw new IllegalArgumentException("Invalid direction: " + direction);
        };
    }

    private double bearingToNearestExit(Maze maze, Position from) {
        List<Position> exits = maze.getExits();
        if (exits.isEmpty()) {
            return 0.0;
        }

        Position nearest = exits.getFirst();
        int minDist = from.getManhattanDistance(nearest);

        for (int i = 1; i < exits.size(); i++) {
            int dist = from.getManhattanDistance(exits.get(i));

            if (dist < minDist) {
                minDist = dist;

                nearest = exits.get(i);
            }
        }

        int dx = nearest.getX() - from.getX();
        int dy = nearest.getY() - from.getY();

        return Math.toDegrees(Math.atan2(dy, dx));
    }

    private GameStateDto toGameStateDto(GameSession session, String id, List<String> events) {
        Maze maze = session.getMaze();
        String[][] cells = new String[maze.getHeight()][maze.getWidth()];

        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                CellType type = maze.getCell(new Position(x, y)).getType();
                cells[y][x] = type.name();
            }
        }

        Position heroPos = session.getHeroPos();
        List<PositionDto> enemyDtos = new ArrayList<>();

        for (Enemy enemy : session.getEnemies()) {
            Position pos = enemy.getPosition();

            enemyDtos.add(new PositionDto(pos.getX(), pos.getY()));
        }

        List<PositionDto> gemDtos = new ArrayList<>();
        for (var gem : session.getGems()) {
            Position pos = gem.getLocation();
            gemDtos.add(new PositionDto(pos.getX(), pos.getY()));
        }

        String state = switch (session.getState()) {
            case IN_PROGRESS -> "IN_PROGRESS";
            case WON -> "WON";
            case LOST -> "LOST";
        };

        HudDto hud = null;
        HudProjector projector = this.hudProjectors.get(id);
        if (projector != null) {
            hud = projector.toDto();
        }

        return new GameStateDto(
                id,
                state,
                session.getLevel(),
                maze.getWidth(),
                maze.getHeight(),
                cells,
                new PositionDto(heroPos.getX(), heroPos.getY()),
                enemyDtos,
                gemDtos,
                hud,
                events
        );
    }
}
