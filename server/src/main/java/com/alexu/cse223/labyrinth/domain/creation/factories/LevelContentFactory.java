package com.alexu.cse223.labyrinth.domain.creation.factories;

import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Abstract factory that creates cell inhabitants (such as {@link Enemy} and
 * {@link Gem} instances) for a given difficulty {@link com.alexu.cse223.labyrinth.domain.model.Level}.
 *
 * <p>Each concrete implementation produces content matched to its difficulty
 * level. Factories are registered in a {@link LevelRegistry} singleton; the
 * registry is responsible for mapping levels to factories, keeping this
 * interface free of hardcoded level-to-class mappings. Adding a new level
 * requires only a new factory implementation and a registration call — no
 * existing class changes.</p>
 */
public interface LevelContentFactory {

    /**
     * Creates an {@link Enemy} at a position selected internally by this
     * factory's spawn-selection logic. The factory picks a valid cell based on
     * the level's hardness, the hero's position (the maze entrance), and
     * already-taken cells, so no position argument is required.
     *
     * @return a new {@link Enemy} instance with its movement behavior assigned
     */
    Enemy createEnemy();

    /**
     * Creates a {@link Gem} at a position chosen internally by this factory's
     * spawn-selection logic. The factory picks a valid free floor cell itself,
     * so no position argument is required.
     *
     * @return a new {@link Gem} instance placed at a factory-selected position
     */
    Gem createGem();

    /**
     * Sets the maze this factory uses to select valid spawn positions. This is
     * required because {@link #createEnemy()} and {@link #createGem()} take no
     * position arguments; the factory needs the maze to know which cells are
     * valid for spawning.
     *
     * @param maze the maze, must not be {@code null}
     * @throws NullPointerException if {@code maze} is {@code null}
     */
    void setMaze(Maze maze);

    /**
     * Creates an independent factory using the given seed.
     *
     * @param seed the seed used for spawn selection
     * @return a new factory instance
     */
    LevelContentFactory createNew(long seed);
}
