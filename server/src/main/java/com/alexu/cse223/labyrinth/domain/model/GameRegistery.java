package com.alexu.cse223.labyrinth.domain.model;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The single place that holds all live game sessions and the catalogue of available
 * mazes. There is exactly one instance, reached through {@link #getInstance()}.
 * All methods are safe to call from several request threads.
 */
public class GameRegistery {

    private static GameRegistery instance;

    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Maze> mazes = new ConcurrentHashMap<>();

    private GameRegistery() { }

    /**
     * Gives the one registry of the application, creating it on the first call. The
     * check and creation are synchronized, so two threads cannot create two instances.
     *
     * @return the shared instance
     */
    public static GameRegistery getInstance() {
        synchronized (GameRegistery.class) {
            if (instance == null) {
                instance = new GameRegistery();
            }
            return instance;
        }
    }

    /**
     * Stores a session so it can be found by its id. A session with the same id is
     * replaced, which is how a restart swaps in the new game.
     *
     * @param session the session to store; must not be {@code null}
     * @throws NullPointerException if the session is {@code null}
     */
    public void registerSession(GameSession session) {
        Objects.requireNonNull(session);
        sessions.put(session.getId(), session);
    }

    /**
     * Finds a session by id.
     *
     * @param id the session id; must not be {@code null}
     * @return the session, or {@code null} if there is none with that id
     * @throws NullPointerException if the id is {@code null}
     */
    public GameSession getSession(String id) {
        return sessions.get(id);
    }

    /**
     * Removes a session, for example when the client deletes the game.
     *
     * @param id the session id
     * @return {@code true} if a session was removed, {@code false} if none had that id
     */
    public boolean removeSession(String id) {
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
        mazes.put(Objects.requireNonNull(id), Objects.requireNonNull(maze));
    }

    /**
     * Finds a maze by id.
     *
     * @param id the maze id; must not be {@code null}
     * @return the maze, or {@code null} if there is none with that id
     * @throws NullPointerException if the id is {@code null}
     */
    public Maze getMaze(String id) {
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
