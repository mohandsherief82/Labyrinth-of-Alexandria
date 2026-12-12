package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.MazeTemplate;
import com.alexu.cse223.labyrinth.domain.model.Maze;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The single place that holds all live game sessions and the catalogue of available
 * maze templates. There is exactly one instance, reached through {@link #getInstance()}.
 * All methods are safe to call from several request threads.
 *
 * <p>Mazes are stored as lightweight {@link MazeTemplate} records (seed, width, height)
 * rather than full cell grids. Because {@link com.alexu.cse223.labyrinth.domain.creation.MazeGenerator}
 * is deterministic for a given seed, the full maze can be regenerated on demand,
 * keeping memory usage low even with many templates.</p>
 */
public class GameRegistry {

    private static volatile GameRegistry instance;

    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, MazeTemplate> mazeTemplates = new ConcurrentHashMap<>();
    private final Map<String, Maze> loadedMazes = new ConcurrentHashMap<>();

    private GameRegistry() {
        if (instance != null) {
            throw new IllegalStateException("GameRegistry already initialized");
        }
    }

    /**
     * Gives the one registry of the application, creating it on the first call. The
     * check and creation use double-checked locking with a {@code volatile} field,
     * so two threads cannot create two instances and uninitialized state is never observed.
     *
     * @return the shared instance
     */
    public static GameRegistry getInstance() {
        GameRegistry localRef = instance;

        if (localRef == null) {
            synchronized (GameRegistry.class) {

                localRef = instance;
                if (localRef == null) {
                    localRef = new GameRegistry();

                    instance = localRef;
                }
            }
        }

        return localRef;
    }

    /**
     * Stores a session so it can be found by its id. A session with the same id is
     * replaced, which is how a restart swaps in the new game.
     *
     * @param session the session to store; must not be {@code null}
     * @throws NullPointerException if {@code session} or {@code session.getId()} is {@code null}
     */
    public void registerSession(GameSession session) {
        Objects.requireNonNull(session, "session must not be null");

        String id = Objects.requireNonNull(session.getId(), "session id must not be null");

        sessions.put(id, session);
    }

    /**
     * Finds a session by id.
     *
     * @param id the session id; must not be {@code null}
     * @return the session, or {@code null} if there is none with that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public GameSession getSession(String id) {
        Objects.requireNonNull(id, "id must not be null");

        return sessions.get(id);
    }

    /**
     * Removes a session, for example when the client deletes the game.
     *
     * @param id the session id; must not be {@code null}
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public void removeSession(String id) {
        Objects.requireNonNull(id, "id must not be null");

        sessions.remove(id);
    }

    /**
     * Registers a maze template in the catalogue. A template with the same id is
     * replaced. The template is not validated here; the caller must ensure that the
     * seed can generate a valid maze before registering.
     *
     * @param id    the id clients use to choose the maze; must not be {@code null}
     * @param seed  the RNG seed used to generate the maze
     * @param width number of columns (between 8 and 40)
     * @param height numbernumber of rows (between 8 and 40)
     * @throws NullPointerException if {@code id} is {@code null}
     * @throws IllegalArgumentException if width or height is outside 8-40
     */
    public void registerMazeTemplate(String id, long seed, int width, int height) {
        Objects.requireNonNull(id, "id must not be null");

        if (width < 8 || width > 40 || height < 8 || height > 40) {
            throw new IllegalArgumentException("Maze dimensions must be between 8 and 40, got: (" + width + "x" + height + ")");
        }

        mazeTemplates.put(id, new MazeTemplate(seed, width, height));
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

        return mazeTemplates.get(id);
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

        boolean removedTemplate = mazeTemplates.remove(id) != null;
        boolean removedMaze = loadedMazes.remove(id) != null;

        return removedTemplate || removedMaze;
    }

    /**
     * Lists the ids of the available maze templates, for the maze list endpoint.
     *
     * @return a snapshot of the ids; changing it does not affect the registry
     */
    public Set<String> getMazeIds() {
        Set<String> ids = new java.util.HashSet<>(mazeTemplates.keySet());
        ids.addAll(loadedMazes.keySet());

        return Set.copyOf(ids);
    }

    /**
     * Counts the sessions currently stored.
     *
     * @return the number of live sessions
     */
    public int sessionCount() {
        return sessions.size();
    }

    /**
     * Removes every session and maze template. It exists for tests, since the instance is
     * shared by the whole JVM and tests would otherwise affect each other.
     */
    public void clear() {
        sessions.clear();
        mazeTemplates.clear();
        loadedMazes.clear();
    }

    /**
     * Registers an already loaded maze in the catalogue.
     *
     * @param id the maze identifier
     * @param maze the loaded maze
     */
    public void registerLoadedMaze(String id, Maze maze) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(maze, "maze must not be null");

        loadedMazes.put(id, maze);
    }

    /**
     * Finds an already loaded maze by id.
     *
     * @param id the maze identifier
     * @return the loaded maze, or null if it does not exist
     */
    public Maze getLoadedMaze(String id) {
        Objects.requireNonNull(id, "id must not be null");

        return loadedMazes.get(id);
    }
}
