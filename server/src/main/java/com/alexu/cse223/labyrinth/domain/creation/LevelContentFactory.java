package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Abstract factory that creates cell inhabitants (such as {@link Enemy} and
 * {@link Gem} instances) for a given difficulty {@link Level}.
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
     * Creates an {@link Enemy} at the given {@link Position}, configured with
     * the movement behavior for this difficulty level.
     *
     * @param pos the starting {@link Position} of the enemy
     * @return a new {@link Enemy} instance with its movement behavior assigned
     */
    Enemy createEnemy(Position pos);

    /**
     * Creates a {@link Gem} at the given {@link Position}.
     *
     * <p>By default, returns a standard {@link Gem} at {@code pos}; concrete
     * factories may override this method if a level requires custom gems.</p>
     *
     * @param pos the {@link Position} where the gem should appear
     * @return a new {@link Gem} instance
     */
    default Gem createGem(Position pos) {
        return new Gem(pos);
    }
}
