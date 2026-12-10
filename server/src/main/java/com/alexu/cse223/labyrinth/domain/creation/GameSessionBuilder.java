package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;

import java.util.Objects;

/**
 * Collects the settings of a game and assembles a {@link GameSession} from them.
 * Gem rate, gem limit and enemy count have defaults; the other settings are required.
 * A builder is not thread-safe and should be used for one session at a time.
 */
public class GameSessionBuilder {

    private static final double DEFAULT_GEM_RATE = 0.15;
    private static final int DEFAULT_MAX_GEMS = 3;
    private static final int DEFAULT_ENEMY_COUNT = 2;

    private final Level level;
    private final RandomSource random;
    private final Hero hero;

    private Maze maze;
    private LevelContentFactory factory;
    private Enemy[] enemies;
    private int enemyCount = DEFAULT_ENEMY_COUNT;
    private int maxGems = DEFAULT_MAX_GEMS;
    private double gemRate = DEFAULT_GEM_RATE;

    /**
     * Creates a builder with the required settings.
     *
     * @param level  the difficulty level; must not be {@code null}
     * @param random the source of all randomness; must not be {@code null}
     * @param hero   the hero, standing on the entrance; must not be {@code null}
     * @throws NullPointerException if any argument is {@code null}
     */
    public GameSessionBuilder(Level level, RandomSource random, Hero hero) {
        this.level = Objects.requireNonNull(level, "level must not be null");
        this.random = Objects.requireNonNull(random, "random must not be null");
        this.hero = Objects.requireNonNull(hero, "hero must not be null");
    }

    /**
     * Sets the maze to play.
     *
     * @param maze the maze, which must not be null
     * @return this builder
     * @throws NullPointerException if the maze is null
     */
    public GameSessionBuilder setMaze(Maze maze) {
        this.maze = Objects.requireNonNull(maze, "maze must not be null");
        return this;
    }

    /**
     * Sets the content factory for this difficulty level.
     *
     * @param factory the factory, which must not be null
     * @return this builder
     * @throws NullPointerException if the factory is null
     */
    public GameSessionBuilder factory(LevelContentFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory must not be null");
        return this;
    }

    /**
     * Sets how many enemies the session starts with.
     *
     * @param count the number of enemies; at least 2
     * @return this builder
     * @throws IllegalArgumentException if the count is less than 2
     */
    public GameSessionBuilder setEnemyCount(int count) {
        if (count < 2) {
            throw new IllegalArgumentException("At least 2 enemies are required");
        }
        this.enemyCount = count;
        return this;
    }

    /**
     * Sets the most gems that may lie on the board at once.
     *
     * @param gems the limit; zero disables gems
     * @return this builder
     * @throws IllegalArgumentException if the limit is negative
     */
    public GameSessionBuilder setMaxGems(int gems) {
        if (gems < 0) {
            throw new IllegalArgumentException("Gem limit must not be negative");
        }
        this.maxGems = gems;
        return this;
    }

    /**
     * Sets the probability that a gem spawns at the end of a turn.
     *
     * @param rate a probability from 0 to 1 inclusive
     * @return this builder
     * @throws IllegalArgumentException if the rate is outside that range
     */
    public GameSessionBuilder setGemRate(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("Gem rate must be between 0 and 1");
        }
        this.gemRate = rate;
        return this;
    }

    /**
     * Creates the enemies and places each on its own cell. Each enemy's position
     * is selected internally by the factory's spawn-selection logic
     * ({@link LevelContentFactory#createEnemy()}), which picks a valid cell based
     * on the level's hardness, the hero's position, and already-taken cells, so
     * two enemies never share a cell.
     *
     * @return this builder
     * @throws IllegalStateException if the maze or factory is not set
     */
    public GameSessionBuilder addEnemies() {
        if (maze == null) {
            throw new IllegalStateException("Cannot add enemies without a maze");
        }
        if (factory == null) {
            throw new IllegalStateException("Cannot add enemies without a factory");
        }

        factory.setMaze(maze);

        Enemy[] enemies = new Enemy[enemyCount];
        for (int i = 0; i < enemyCount; i++) {
            enemies[i] = factory.createEnemy();
        }

        this.enemies = enemies;
        return this;
    }

    /**
     * Assembles the session from the collected settings.
     *
     * @return a new session ready for its first turn
     * @throws IllegalStateException if the maze, factory, or enemies have not been set
     */
    public GameSession build() {
        if (maze == null) {
            throw new IllegalStateException("Cannot build a session without a maze");
        }
        if (factory == null) {
            throw new IllegalStateException("Cannot build a session without a factory");
        }
        if (enemies == null) {
            throw new IllegalStateException("Cannot build a session without enemies");
        }

        return new GameSession(maze, level, random, hero, maxGems, gemRate, enemies, enemyCount, factory);
    }
}
