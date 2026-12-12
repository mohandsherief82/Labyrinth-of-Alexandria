package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeTemplate;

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
public interface GameRepository {

    /**
     * The singleton instance of the registry.
     */
    GameRepository INSTANCE = new InMemoryGameRepository();

    /**
     * Returns the singleton {@link GameRepository} instance.
     *
     * @return the single {@link GameRepository} instance
     */
    static GameRepository getInstance() {
        return INSTANCE;
    }

    /**
     * Stores a session so it can be found by its id. A session with the same id is
     * replaced, which is how a restart swaps in the new game.
     *
     * @param session the session to store; must not be {@code null}
     * @throws NullPointerException if {@code session} or {@code session.getId()} is {@code null}
     */
    void registerSession(GameSession session);

    /**
     * Finds a session by id.
     *
     * @param id the session id; must not be {@code null}
     * @return the session, or {@code null} if there is none with that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    GameSession getSession(String id);

    /**
     * Removes a session from the registry.
     *
     * @param id the session id to remove; must not be {@code null}
     * @throws NullPointerException if {@code id} is {@code null}
     */
    void removeSession(String id);

    /**
     * Registers a maze template in the catalogue. A template with the same id is
     * replaced. The template is not validated here; the caller must ensure that the
     * seed can generate a valid maze before registering.
     *
     * @param id    the id clients use to choose the maze; must not be {@code null}
     * @param seed  the RNG seed used to generate the maze
     * @param width number of columns (between 8 and 40)
     * @param height number of rows (between 8 and 40)
     * @throws NullPointerException if {@code id} is {@code null}
     * @throws IllegalArgumentException if width or height is outside 8-40
     */
    void registerMazeTemplate(String id, long seed, int width, int height);

    /**
     * Finds a maze template by id.
     *
     * @param id the template id; must not be {@code null}
     * @return the {@link MazeTemplate}, or {@code null} if there is none with that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    MazeTemplate getMazeTemplate(String id);

    /**
     * Deletes a maze template from the catalogue.
     *
     * @param id the template id; must not be {@code null}
     * @return {@code true} if a template was removed, {@code false} if none had that id
     * @throws NullPointerException if {@code id} is {@code null}
     */
    boolean deleteMazeTemplate(String id);

    /**
     * Returns the ids of all registered maze templates.
     *
     * @return a snapshot of the ids; changing it does not affect the registry
     */
    Set<String> getMazeIds();

    /**
     * Returns the number of active game sessions.
     *
     * @return the number of live sessions
     */
    int sessionCount();

    /**
     * Registers an already loaded maze in the catalogue.
     *
     * @param id     the maze identifier
     * @param maze   the loaded maze
     */
    void registerLoadedMaze(String id, Maze maze);

    /**
     * Finds an already loaded maze by id.
     *
     * @param id the maze identifier
     * @return the loaded maze, or {@code null} if not found
     */
    Maze getLoadedMaze(String id);

    /**
     * Adds clear memory functionality to the repository
     */
    void clear();
}
