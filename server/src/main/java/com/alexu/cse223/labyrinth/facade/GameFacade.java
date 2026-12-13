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
import com.alexu.cse223.labyrinth.domain.model.Compass;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeTemplate;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.adapter.MazeFileGenerator;
import com.alexu.cse223.labyrinth.repository.GameRepository;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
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
     * @param sessionId the saved session ID
     * @param savedAt   the timestamp when it was saved
     */
    public record SavedSessionInfo(String sessionId, Instant savedAt) {}

    /**
     * Constructs the facade with all required dependencies injected.
     *
     * @param registry the game session and maze template registry
     * @param levelRegistry the difficulty level to factory registry
     * @param eventPublisher the domain event publisher for observer notification
     * @param engine the game turn engine
     * @param mazeGenerator the procedural maze generator
     * @param seed the RNG seed used to initialise the facade's internal random source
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

    /**
     * Constructs the facade with a custom maze directory.
     *
     * @param registry the game session and maze template registry
     * @param levelRegistry the difficulty level to factory registry
     * @param eventPublisher the domain event publisher for observer notification
     * @param engine the game turn engine
     * @param mazeGenerator the procedural maze generator
     * @param seed the RNG seed used to initialise the facade's internal random source
     * @param mazeDirectory the directory used to store maze template files
     * @throws NullPointerException if any dependency is {@code null}
     */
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
            Maze maze = generateMaze(id);

            if (maze == null) {
                continue;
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
     * Registers a maze template in the catalogue and saves it as a JSON file.
     * The template is only stored after a maze has been successfully generated
     * from the seed, ensuring that invalid seeds are never persisted.
     *
     * @param id the unique maze identifier; must not be {@code null}
     * @param seed the RNG seed used to generate the maze
     * @param width number of columns (between 8 and 40)
     * @param height number of rows (between 8 and 40)
     * @throws NullPointerException if {@code id} is {@code null}
     * @throws IllegalArgumentException if the id already exists, the seed cannot
     *                                  generate a valid maze, or dimensions are outside 8-40
     */
    public void saveMazeTemplate(String id, long seed, int width, int height) {

        if (registry.getMazeIds().contains(id)
                || Files.exists(mazeDirectory.resolve(id + ".json"))
                || Files.exists(mazeDirectory.resolve(id + ".txt"))) {
            throw new IllegalArgumentException("A maze with id '" + id + "' already exists");
        }

        Maze maze = mazeGenerator.generate(seed, width, height);
        Path file = mazeDirectory.resolve(id + ".json");

        try {
            Files.createDirectories(mazeDirectory);
            Files.createFile(file);

            MazeFileGenerator.saveJsonMaze(maze, file);
            registry.registerMazeTemplate(id, seed, width, height);

        } catch (FileAlreadyExistsException e) {
            throw new IllegalArgumentException("A maze with id '" + id + "' already exists");

        } catch (IOException e) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }

            throw new IllegalStateException("Could not save maze template: " + id, e);

        } catch (RuntimeException e) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }

            throw e;
        }
    }

    /**
     * Generates a maze from a registered template or returns an already loaded maze.
     *
     * @param id the maze template identifier
     * @return the generated or loaded maze, or {@code null} if it does not exist
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public Maze generateMaze(String id) {
        Objects.requireNonNull(id, "id must not be null");

        Maze maze = registry.getLoadedMaze(id);

        if (maze != null) {
            return maze;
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
     * otherwise a new maze is generated procedurally from the provided seed and dimensions.
     *
     * @param req start-game parameters including maze ID, difficulty level, and optional seed
     * @return the newly created {@link GameStateDto} positioned at the maze entrance
     * @throws NullPointerException if {@code req} or {@code req.level()} is {@code null}
     * @throws IllegalArgumentException if no factory is registered for the given level
     */
    public GameStateDto startGame(StartGameRequestDto req) {
        Objects.requireNonNull(req, "request must not be null");
        Objects.requireNonNull(req.level(), "level must not be null");
        validateStartGameRequest(req);

        long seed = req.seed() != null ? req.seed() : seededRandomSource.nextLong();

        Maze maze;

        if (req.ignoreId()) {
            maze = mazeGenerator.generate(seed, req.width(), req.height());
        }
        else {
            maze = registry.getLoadedMaze(req.mazeId());
            if (maze == null) {
                MazeTemplate template = registry.getMazeTemplate(req.mazeId());

                if (template != null) {
                    maze = mazeGenerator.generate(
                            template.seed(),
                            template.width(),
                            template.height());
                }
                else {
                    maze = mazeGenerator.generate(seed, req.width(), req.height());
                }
            }
        }

        Hero hero = new Hero(3, maze.getEntrance());

        LevelContentFactory factory = levelRegistry.getFactory(req.level());

        if (factory == null) {
            throw new IllegalArgumentException("No factory registered for level: " + req.level());
        }

        factory = factory.createNew(seed);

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

        // Starting a game does not save a maze file.
        // Only saveMazeTemplate() writes a file when requested by the user.
        registry.registerSession(session);

        HudProjector projector = new HudProjector(
                session.getId(),
                session.getLevel()
        );

        projector.setLives(hero.getLives());
        projector.setPosition(
                hero.getPosition().getX(),
                hero.getPosition().getY()
        );

        projector.setCompassBearing(Compass.bearingDegrees(
                hero.getPosition(),
                Compass.nearestExit(hero.getPosition(), maze.getExits())
        ));

        hudProjectors.put(sessionId, projector);
        eventPublisher.subscribe(projector);

        return toGameStateDto(session, sessionId, List.of(), null);
    }

    /**
     * Validates the maze information supplied by the frontend.
     *
     * @param req the start-game request
     */
    private void validateStartGameRequest(StartGameRequestDto req) {
        Objects.requireNonNull(req.mazeId(), "mazeId must not be null");

        if (req.mazeId().isBlank()) {
            throw new IllegalArgumentException("Maze name must not be blank");
        }

        if ((req.width() == null) != (req.height() == null)) {
            throw new IllegalArgumentException("Both maze width and height must be supplied");
        }

        if (registry.getLoadedMaze(req.mazeId()) == null
                && registry.getMazeTemplate(req.mazeId()) == null
                && req.width() == null) {
            throw new IllegalArgumentException(
                    "Unknown maze id. Supply width and height to generate a new maze");
        }

        if (req.width() != null
                && (req.width() < 8 || req.width() > 40
                || req.height() < 8 || req.height() > 40)) {
            throw new IllegalArgumentException("Maze dimensions must be between 8 and 40");
        }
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
     * @param id unique id of the active game session
     * @param req movement payload containing the cardinal direction
     * @return updated {@link GameStateDto} reflecting the hero's new position and emitted turn events
     * @throws NullPointerException if {@code id} or {@code req} is {@code null}
     * @throws IllegalArgumentException if the direction is not one of UP, DOWN, LEFT, RIGHT
     */
    public GameStateDto move(String id, MoveRequestDto req) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(req, "request must not be null");

        GameSession session = registry.getSession(id);
        if (session == null) {
            return null;
        }

        Direction dir = parseDirection(req.direction());
        List<DomainEvent> domainEvents = engine.playTurn(session, dir);

        HudProjector projector = hudProjectors.get(id);
        if (projector != null) {
            Position heroPos = session.getHeroPos();
            projector.setPosition(heroPos.getX(), heroPos.getY());
            projector.setCompassBearing(Compass.bearingDegrees(
                    heroPos,
                    Compass.nearestExit(heroPos, session.getMaze().getExits())
            ));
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
            projector.setCompassBearing(Compass.bearingDegrees(
                    entrance,
                    Compass.nearestExit(entrance, session.getMaze().getExits())
            ));
        }

        return toGameStateDto(session, id, List.of(new GameEventDto("GameRestarted")), null);
    }

    /**
     * Saves the session information in memory so it can be identified as saved.
     *
     * @param id unique id of the game session to save; must not be {@code null}
     * @param saveName user-specified name for this saved session; must not be {@code null},
     *                 must be between 5 and 30 characters, and contain only letters,
     *                 digits, and spaces
     * @return {@code true} if the session was saved, {@code false} if no session exists
     * @throws NullPointerException if {@code id} or {@code saveName} is {@code null}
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

    /**
     * Looks up a game session by ID.
     *
     * @param id the session ID
     * @return the matching GameSession
     */
    protected GameSession getGameSession(String id) {
        return this.registry.getSession(id);
    }

    /**
     * Deletes a saved maze template from both the catalogue and the mazes folder.
     *
     * @param id the template id
     * @return true if a template was removed, false if none had that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public boolean deleteMazeTemplate(String id) {
        Objects.requireNonNull(id, "id must not be null");

        if (!registry.getMazeIds().contains(id)) {
            return false;
        }

        try {
            Files.deleteIfExists(mazeDirectory.resolve(id + ".json"));
            Files.deleteIfExists(mazeDirectory.resolve(id + ".txt"));

        } catch (IOException e) {
            throw new IllegalStateException("Could not delete maze template: " + id, e);
        }

        return registry.deleteMazeTemplate(id);
    }
}
