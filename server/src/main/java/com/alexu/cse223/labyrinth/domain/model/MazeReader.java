package com.alexu.cse223.labyrinth.domain.model;

/**
 * Abstraction over a maze's walkability queries.
 *
 * <p>Movement strategies depend on this interface rather than on the concrete
 * {@link Maze} class, so that a strategy can be tested with any walkability
 * source and the maze implementation can change without touching strategy code.</p>
 */
public interface MazeReader {

    /**
     * Returns whether the given {@link Position} is inside the grid
     * and allows enemy.
     *
     * @param pos the {@link Position} to check
     * @return {@code true} if the cell is walkable by enemy, {@code false} otherwise
     */
    boolean allowsEnemy(Position pos);
}
