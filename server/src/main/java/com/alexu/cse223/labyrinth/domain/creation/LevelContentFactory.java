package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Gem;

/**
 * Factory that produces the inhabitants of a cell (enemies, gems) for a given
 * difficulty level. Per {@code Section 2.3} of the project specification,
 * adding a fourth level requires only a new implementing class and its
 * registration in {@link #forLevel(Level, long)}; no existing class must
 * change.
 *
 * <p>This is the Abstract Factory pattern: each concrete factory produces a
 * matched family of content appropriate to its level.</p>
 */
public interface LevelContentFactory {

    /**
     * Creates an {@link Enemy} at the given {@link Position}, pre-wired with
     * the movement strategy appropriate for this factory's difficulty level.
     *
     * @param pos the starting {@link Position} of the enemy
     * @return a new {@link Enemy} instance with its strategy assigned
     */
    Enemy createEnemy(Position pos);

    /**
     * Creates a {@link Gem} at the given {@link Position}.
     *
     * @param pos the {@link Position} where the gem should appear
     * @return a new {@link Gem} instance
     */
    default Gem createGem(Position pos) {
        return new Gem(pos);
    }

    /**
     * Returns the {@link LevelContentFactory} for the given difficulty
     * {@link Level}. This is the single registration point; adding a new
     * level means adding a new factory class and registering it here.
     *
     * @param level the difficulty level
     * @param seed  the seed used to initialise randomness for this level's content
     * @return the matching factory instance
     */
    static LevelContentFactory forLevel(Level level, long seed) {
        return switch (level) {
            case EASY -> new EasyLevelFactory(seed);
            case MEDIUM -> new MediumLevelFactory(seed);
            case HARD -> new HardLevelFactory();
        };
    }
}
