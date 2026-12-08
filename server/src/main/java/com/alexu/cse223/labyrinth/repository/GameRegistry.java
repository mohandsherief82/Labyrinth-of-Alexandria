package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.GameSession;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The single place that holds all live game sessions and the catalogue of available
 * mazes. There is exactly one instance, reached through {@link #getInstance()}.
 * All methods are safe to call from several request threads.
 */
public class GameRegistry {

    private static volatile GameRegistry instance;

    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Maze> mazes = new ConcurrentHashMap<>();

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
     * @return {@code true} if a session was removed, {@code false} if none had that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public boolean removeSession(String id) {
        Objects.requireNonNull(id, "id must not be null");

        return sessions.remove(id) != null;
    }

    /**
     * Adds a maze to the catalogue. A maze with the same id is replaced. The registry
     * does not validate the maze; the loader must already have checked it.
     *
     * @param id   the id clients use to choose the maze; must not be {@code null}
     * @param maze the maze; must not be {@code null}
     * @throws NullPointerException if either argument is {@code null}
     */
    public void registerMaze(String id, Maze maze) {
        Objects.requireNonNull(id, "id must not be null");

        Objects.requireNonNull(maze, "maze must not be null");

        mazes.put(id, maze);
    }

    /**
     * Finds a maze by id.
     *
     * @param id the maze id; must not be {@code null}
     * @return the maze, or {@code null} if there is none with that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    public Maze getMaze(String id) {
        Objects.requireNonNull(id, "id must not be null");

        return mazes.get(id);
    }

    /**
     * Lists the ids of the available mazes, for the maze list endpoint.
     *
     * @return a snapshot of the ids; changing it does not affect the registry
     */
    public Set<String> getMazeIds() {
        return Set.copyOf(mazes.keySet());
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
     * Removes every session and maze. It exists for tests, since the instance is
     * shared by the whole JVM and tests would otherwise affect each other.
     */
    public void clear() {
        sessions.clear();
        mazes.clear();
    }
}
