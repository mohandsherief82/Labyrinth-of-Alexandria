package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.api.dto.GameEventDto;
import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.api.dto.MoveRequestDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequestDto;
import com.alexu.cse223.labyrinth.domain.creation.GameSessionBuilder;
import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.DomainEvent;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.events.Lost;
import com.alexu.cse223.labyrinth.domain.events.Won;
import com.alexu.cse223.labyrinth.domain.events.listener.HudProjector;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeTemplate;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.model.Compass;
import com.alexu.cse223.labyrinth.adapter.MazeFileGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application facade serving as the single entry point from the REST layer into the game domain.
 * Coordinates session lifecycle, turn execution, maze template management, and HUD/DTO
 * projection so controllers never interact directly with the engine, maze, or event bus.
 *
 * <p>The facade receives all its dependencies ({@link GameEngine}, {@link EventPublisher},
 * {@link MazeGenerator}, {@link LevelRegistry}, {@link GameRepository}) through constructor
 * injection, keeping the REST layer thin and the domain free of Spring imports.</p>
 *
 * <p>Mazes are stored as lightweight {@link MazeTemplate} records (seed, width, height) rather
 * than full cell grids. Because {@link MazeGenerator} is deterministic for a given seed, the full
 * maze can be regenerated on demand, keeping memory usage low even with many templates.</p>
 */
public class GameFacade {

    private final GameRepository registry;
    private final LevelRegistry levelRegistry;
    private final EventPublisher eventPublisher;
    private final GameEngine engine;
    private final MazeGenerator mazeGenerator;
    private final SeededRandomSource seededRandomSource;
    private final Path mazeDirectory;

    private final Map<String, HudProjector> hudProjectors = new ConcurrentHashMap<>();
    private final Map<String, SavedSessionInfo> savedSessions = new ConcurrentHashMap<>();

    /**
     * Saved session information: the session ID and when it was saved.
     */
    public record SavedSessionInfo(String sessionId, Instant savedAt) {}

    /**
     * Constructs the facade with all required dependencies injected.
     *
     * @param registry      the game session and maze template registry
     * @param levelRegistry the difficulty level to factory registry
     * @param eventPublisher the domain event publisher for observer notification
     * @param engine        the game turn engine
     * @param mazeGenerator the procedural maze generator
     * @param seed          the RNG seed used to initialise the facade's internal
     *                      random source. This seed is used to generate random
     *                      seeds for new games when the client does not supply one.
     * @throws NullPointerException if any dependency is {@code null}
     */
    public GameFacade(GameRepository registry,
                      LevelRegistry levelRegistry,
                      EventPublisher eventPublisher,
                      GameEngine engine,
                      MazeGenerator mazeGenerator,
                      long seed) {
        this(registry, levelRegistry, eventPublisher, engine, mazeGenerator,
                seed, MazeFileGenerator.getMazeDirectory());
    }

    public GameFacade(GameRepository registry,
                      LevelRegistry levelRegistry,
                      EventPublisher eventPublisher,
                      GameEngine engine,
                      MazeGenerator mazeGenerator,
                      long seed,
                      Path mazeDirectory) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
        this.levelRegistry = Objects.requireNonNull(levelRegistry, "levelRegistry must not be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher must not be null");
        this.engine = Objects.requireNonNull(engine, "engine must not be null");
        this.mazeGenerator = Objects.requireNonNull(mazeGenerator, "mazeGenerator must not be null");
        this.mazeDirectory = Objects.requireNonNull(mazeDirectory, "mazeDirectory must not be null");
        this.seededRandomSource = new SeededRandomSource(seed);
    }

    /**
     * Returns summary metadata for all maze templates currently registered in the
     * catalogue. Each template is procedurally generated on demand to compute
     * exit and loophole counts.
     *
     * @return list of available {@link MazeSummaryDto} entries; never {@code null}
     */
    public List<MazeSummaryDto> listMazes() {
        List<MazeSummaryDto> summaries = new ArrayList<>();

        for (String id : registry.getMazeIds()) {
            Maze maze = registry.getLoadedMaze(id);

            if (maze == null) {
                MazeTemplate template = registry.getMazeTemplate(id);

                if (template == null) {
                    continue;
                }

                maze = mazeGenerator.generate(
                        template.seed(),
                        template.width(),
                        template.height()
                );
            }

            summaries.add(
                    new MazeSummaryDto(
                            id,
                            maze.getWidth(),
                            maze.getHeight(),
                            maze.getExits().size(),
                            maze.getLoopholePairs().size() / 2
                    )
            );
        }

        return summaries;
    }

    /**
     * Registers a maze template in the catalogue so it can be selected when
     * starting a game. The template is only stored after a maze has been
     * successfully generated from the seed, ensuring that invalid seeds are
     * never persisted.
     *
     * @param id    the unique maze identifier; must not be {@code null}
     * @param seed  the RNG seed used to generate the maze
     * @param width number of columns (between 8 and 40)
     * @param height number of rows (between 8 and 40)
     * @throws NullPointerException     if {@code id} is {@code null}
     * @throws IllegalArgumentException if the seed cannot generate a valid maze
     *                                  or dimensions are outside 8-40
     */
    public void saveMazeTemplate(String id, long seed, int width, int height) {
        Objects.requireNonNull(id, "id must not be null");

        // Validate that the seed can generate a valid maze before persisting
        try {
            mazeGenerator.generate(seed, width, height);
            // If we get here, the maze generated successfully
            registry.registerMazeTemplate(id, seed, width, height);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Seed " + seed + " cannot generate a valid maze with dimensions " +
                            width + "x" + height + ": " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a maze template from the catalogue.
     *
     * @param id the template id; must not be {@code null}
     * @return {@code true} if a template was removed, {@code false} if none had that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public boolean deleteMazeTemplate(String id) {
        Objects.requireNonNull(id, "id must not be null");
        return registry.deleteMazeTemplate(id);
    }

    /**
     * Finds a maze template by id.
     *
     * @param id the template id; must not be {@code null}
     * @return the {@link MazeTemplate}, or {@code null} if there is none with that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public MazeTemplate getMazeTemplate(String id) {
        Objects.requireNonNull(id, "id must not be null");
        return registry.getMazeTemplate(id);
    }

    /**
     * Generates a {@link Maze} from a registered template on demand. Because the
     * generator is deterministic, the same template always produces the same maze.
     *
     * @param id the template id; must not be {@code null}
     * @return the generated {@link Maze}, or {@code null} if no template exists
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public Maze generateMaze(String id) {
        Objects.requireNonNull(id, "id must not be null");

        Maze loadedMaze = registry.getLoadedMaze(id);

        if (loadedMaze != null) {
            return loadedMaze;
        }

        MazeTemplate template = registry.getMazeTemplate(id);

        if (template == null) {
            return null;
        }

        return mazeGenerator.generate(
                template.seed(),
                template.width(),
                template.height()
        );
    }

    /**
     * Initializes and registers a new game session using the requested maze and difficulty level.
     * If a maze template exists for the given maze id, it is used to generate the maze;
     * otherwise a new maze is generated procedurally from the provided seed.
     *
     * @param req start-game parameters including maze ID, difficulty level, and optional seed
     * @return the newly created {@link GameStateDto} positioned at the maze entrance
     * @throws NullPointerException     if {@code req} or {@code req.level()} is {@code null}
     * @throws IllegalArgumentException if no factory is registered for the given level
     */
    public GameStateDto startGame(StartGameRequestDto req) {
        Objects.requireNonNull(req, "request must not be null");
        Objects.requireNonNull(req.level(), "level must not be null");

        long seed = req.seed() != null ? req.seed() : seededRandomSource.nextLong();

        // Obtain the selected maze
        Maze maze = registry.getLoadedMaze(req.mazeId());
        boolean generatedMaze = false;

        if (maze == null) {
            MazeTemplate template = registry.getMazeTemplate(req.mazeId());

            if (template == null) {
                throw new IllegalArgumentException("Unknown maze id: " + req.mazeId());
            }

            maze = mazeGenerator.generate(
                    template.seed(),
                    template.width(),
                    template.height()
            );

            generatedMaze = true;
        }

        // Create hero at the maze entrance
        Hero hero = new Hero(3, maze.getEntrance());

        // Look up the factory for this difficulty level
        LevelContentFactory factory = levelRegistry.getFactory(req.level());
        if (factory == null) {
            throw new IllegalArgumentException("No factory registered for level: " + req.level());
        }
        factory = factory.createNew(seed);

        // Build the session via the builder
        GameSession session = new GameSessionBuilder(
                req.level(),
                new SeededRandomSource(seed),
                hero
        ).setMaze(maze)
                .factory(factory)
                .setEnemyCount(2)
                .setMaxGems(3)
                .setGemRate(0.15)
                .addEnemies()
                .build();

        String sessionId = session.getId();
        if (generatedMaze) {
            try {
                int number = 1;
                while (Files.exists(mazeDirectory.resolve("maze" + number + ".json"))) {
                    number++;
                }
                MazeFileGenerator.saveJsonMaze(maze, mazeDirectory.resolve("maze" + number + ".json"));

            } catch (IOException e) {
                throw new IllegalStateException("Could not save generated maze", e);
            }
        }
        
        // Register the session under its own id (from GameSession) and create its HUD projector
        registry.registerSession(session);
        HudProjector projector = new HudProjector(session.getId(), session.getLevel());

        projector.setLives(hero.getLives());
        projector.setPosition(hero.getPosition().getX(), hero.getPosition().getY());
        projector.setCompassBearing(Compass.bearingDegrees(hero.getPosition(), Compass.nearestExit(hero.getPosition(), maze.getExits())));

        hudProjectors.put(sessionId, projector);

        // Subscribe the projector to game events
        eventPublisher.subscribe(projector);

        return toGameStateDto(session, sessionId, List.of(), null);
    }

    /**
     * Fetches the current state snapshot of a registered game session.
     *
     * @param id unique id of the game session
     * @return the {@link GameStateDto} for {@code id}, or {@code null} if not found
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public GameStateDto getGame(String id) {
        Objects.requireNonNull(id, "id must not be null");
        GameSession session = registry.getSession(id);

        if (session == null) {
            return null;
        }

        return toGameStateDto(session, id, List.of(), null);
    }

    /**
     * Applies one hero movement step in the specified direction and returns the resulting game state.
     *
     * @param id   unique id of the active game session
     * @param req  movement payload containing the cardinal direction
     * @return updated {@link GameStateDto} reflecting the hero's new position and emitted turn events
     * @throws NullPointerException if {@code id} or {@code req} is {@code null}
     * @throws IllegalArgumentException if the direction is not one of UP, DOWN, LEFT, RIGHT
     */
    public GameStateDto move(String id, MoveRequestDto req) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(req, "request must not be null");

        // TODO: Needs fixing.

        GameSession session = registry.getSession(id);
        if (session == null) {
            return null;
        }

        Direction dir = parseDirection(req.direction());
        List<DomainEvent> domainEvents = engine.playTurn(session, dir);

        // Update the HUD after the turn
        HudProjector projector = hudProjectors.get(id);
        if (projector != null) {
            Position heroPos = session.getHeroPos();
            projector.setPosition(heroPos.getX(), heroPos.getY());
            projector.setCompassBearing(Compass.bearingDegrees(heroPos, Compass.nearestExit(heroPos, session.getMaze().getExits())));
        }

        List<GameEventDto> eventDtos = new ArrayList<>();
        Long elapsedTime = null;
        for (DomainEvent domainEvent : domainEvents) {
            if (domainEvent instanceof Won won) {
                elapsedTime = won.getElapsedTime();
                eventDtos.add(new GameEventDto("Won", elapsedTime));
            } else if (domainEvent instanceof Lost lost) {
                elapsedTime = lost.getElapsedTime();
                eventDtos.add(new GameEventDto("Lost", elapsedTime));
            } else {
                eventDtos.add(new GameEventDto(domainEvent.getClass().getSimpleName()));
            }
        }

        return toGameStateDto(session, id, eventDtos, elapsedTime);
    }

    /**
     * Retrieves the latest HUD projection for the specified game session.
     *
     * @param id unique id of the game session
     * @return the session's current {@link HudDto}, or {@code null} if not found
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public HudDto getHud(String id) {
        Objects.requireNonNull(id, "id must not be null");
        HudProjector projector = hudProjectors.get(id);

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
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public GameStateDto restart(String id) {
        Objects.requireNonNull(id, "id must not be null");

        GameSession session = registry.getSession(id);

        if (session == null) {
            return null;
        }

        Position entrance = session.getMaze().getEntrance();
        session.reset();

        HudProjector projector = hudProjectors.get(id);
        if (projector != null) {
            projector.reset(entrance);
            projector.setCompassBearing(Compass.bearingDegrees(entrance, Compass.nearestExit(entrance, session.getMaze().getExits())));
        }

        return toGameStateDto(session, id, List.of(new GameEventDto("GameRestarted")), null);
    }

    /**
     * Saves the entire game session state, including the hero position, enemies on the
     * board, and the last played time. The session is already held in memory by the
     * registry; this method records the save timestamp so the session can be identified
     * as saved and resumed later.
     *
     * @param id         unique id of the game session to save; must not be {@code null}
     * @param saveName   user-specified name for this saved session; must not be {@code null},
     *                   must be between 5 and 30 characters, and contain only letters,
     *                   digits, and spaces
     * @return {@code true} if the session was saved, {@code false} if no session exists
     * @throws NullPointerException     if {@code id} or {@code saveName} is {@code null}
     * @throws IllegalArgumentException if {@code saveName} is shorter than 5 or longer
     *                                  than 30 characters, or contains characters other
     *                                  than letters, digits, and spaces
     */
    public boolean saveSession(String id, String saveName) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(saveName, "saveName must not be null");

        if (saveName.length() < 5 || saveName.length() > 30) {
            throw new IllegalArgumentException(
                "Save name must be between 5 and 30 characters long, got: " + saveName.length());
        }

        if (!saveName.matches("^[a-zA-Z0-9 ]+$")) {
            throw new IllegalArgumentException(
                "Save name must contain only letters, digits, and spaces: " + saveName);
        }

        GameSession session = registry.getSession(id);
        if (session == null) {
            return false;
        }

        savedSessions.put(saveName, new SavedSessionInfo(id, Instant.now()));
        return true;
    }

    /**
     * Returns all saved game sessions along with their last saved time.
     *
     * @return an unmodifiable map of save name to saved session info, containing
     *         the session id and save timestamp
     */
    public Map<String, SavedSessionInfo> getSavedSessions() {
        return Map.copyOf(savedSessions);
    }

    /**
     * Removes a game session and its HUD projector from active storage.
     *
     * @param id unique id of the game session to delete
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public void delete(String id) {
        Objects.requireNonNull(id, "id must not be null");

        registry.removeSession(id);

        HudProjector projector = hudProjectors.remove(id);
        if (projector != null) {
            eventPublisher.unsubscribe(projector);
        }

        savedSessions.entrySet().removeIf(entry -> entry.getValue().sessionId().equals(id));
    }

    // ==================== Private Helpers ====================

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

    private GameStateDto toGameStateDto(GameSession session,
                                        String id,
                                        List<GameEventDto> events,
                                        Long elapsedTime) {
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
        HudProjector projector = hudProjectors.get(id);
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
                events,
                elapsedTime
        );
    }

    protected GameSession getGameSession(String id) {
        return this.registry.getSession(id);
    }
}
