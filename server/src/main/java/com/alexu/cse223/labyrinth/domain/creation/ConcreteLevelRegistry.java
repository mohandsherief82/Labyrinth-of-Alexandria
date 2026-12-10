package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Level;

import java.util.Map;
import java.util.HashMap;
import java.util.Objects;

/**
 * Singleton implementation of {@link LevelRegistry}.
 *
 * <p>Only one instance exists for the lifetime of the game. Factories are
 * typically registered at startup before any gameplay lookups occur.</p>
 */
public class ConcreteLevelRegistry implements LevelRegistry {

    private static final ConcreteLevelRegistry INSTANCE = new ConcreteLevelRegistry();

    private final Map<Level, EnemyFactory> factories;

    private ConcreteLevelRegistry() {
        this.factories = new HashMap<>();
    }

    /**
     * Returns the singleton {@link ConcreteLevelRegistry} instance.
     *
     * @return the single registry instance
     */
    public static ConcreteLevelRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * Registers a factory for the given difficulty level.
     *
     * @param level  the difficulty level (must not be {@code null})
     * @param factory the factory for {@code level} (must not be {@code null})
     * @throws NullPointerException if either argument is {@code null}
     */
    @Override
    public void register(Level level, EnemyFactory factory) {
        Objects.requireNonNull(level, "level must not be null");
        Objects.requireNonNull(factory, "factory must not be null");
        factories.put(level, factory);
    }

    /**
     * Returns the factory registered for the given difficulty level.
     *
     * @param level the difficulty level to look up (must not be {@code null})
     * @return the registered {@link EnemyFactory}, or {@code null} if
     *         none is registered for {@code level}
     * @throws NullPointerException if {@code level} is {@code null}
     */
    @Override
    public EnemyFactory getFactory(Level level) {
        Objects.requireNonNull(level, "level must not be null");
        return factories.get(level);
    }
}
