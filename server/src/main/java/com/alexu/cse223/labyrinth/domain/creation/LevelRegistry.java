package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.model.Level;

/**
 * Registry that maps difficulty levels to their {@link LevelContentFactory}
 * implementations.
 *
 * <p>The registry is a singleton: the game has exactly one creator of level
 * content, and all code that needs a factory for a given level looks it up
 * here. This keeps the factory interface free of hardcoded level-to-class
 * mappings, so adding a fourth (or fifth) level requires only a new factory
 * class and a single registration call — no existing class changes.</p>
 */
public interface LevelRegistry {

    /**
     * Registers a factory for the given difficulty level.
     *
     * @param level  the difficulty level (must not be {@code null})
     * @param factory the factory that creates content for {@code level}
     *                 (must not be {@code null})
     * @throws NullPointerException if either argument is {@code null}
     */
    void register(Level level, LevelContentFactory factory);

    /**
     * Returns the factory registered for the given difficulty level.
     *
     * @param level the difficulty level to look up (must not be {@code null})
     * @return the registered {@link LevelContentFactory}, or {@code null} if
     *         no factory has been registered for {@code level}
     * @throws NullPointerException if {@code level} is {@code null}
     */
    LevelContentFactory getFactory(Level level);
}
