package com.alexu.cse223.labyrinth.domain.creation.factories;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.model.cells.Cell;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract base factory for level content ({@link Enemy} and {@link Gem}).
 * Holds shared state and spawn-selection logic shared by all difficulty
 * factories. Concrete factories provide their own movement strategy and
 * spawn distance band.
 */
public abstract class BaseLevelContentFactory implements LevelContentFactory {
    protected final RandomSource randomizer;
    protected Maze maze;
    protected final Set<Position> taken = new HashSet<>();

    /**
     * Constructs a base content factory using the given seed. The seed is used
     * for spawn-selection randomness only; movement strategies manage their own
     * randomness independently.
     *
     * @param seed the seed used to initialise the random source for spawn
     *             selection
     */
    public BaseLevelContentFactory(long seed) {
        this.randomizer = new SeededRandomSource(seed);
    }

    /**
     * Creates an {@link Enemy} at a spawn-selected position, configured with
     * this factory's movement behavior. Must be implemented by each concrete
     * factory because the movement strategy differs per difficulty level.
     *
     * @return a new {@link Enemy} instance with its movement behavior assigned
     */
    public abstract Enemy createEnemy();

    /**
     * Sets the maze this factory uses to select valid spawn positions.
     *
     * @param maze the maze, must not be {@code null}
     * @throws NullPointerException if {@code maze} is {@code null}
     */
    @Override
    public void setMaze(Maze maze) {
        this.maze = Objects.requireNonNull(maze, "maze must not be null");
    }

    /**
     * Creates a {@link Gem} at a position chosen by {@link #selectSpawn()}.
     *
     * @return a new {@link Gem} instance placed at a factory-selected position
     */
    @Override
    public Gem createGem() {
        Position pos = selectSpawn();
        this.taken.add(pos);
        return new Gem(pos);
    }

    /**
     * Selects a valid spawn position. Candidates are cells that allow enemies,
     * excluding the entrance and already-taken cells, filtered by this
     * factory's distance band from the entrance. If the band is empty, falls
     * back to any valid candidate so the game never fails to start.
     *
     * @return a valid {@link Position} for spawning
     * @throws IllegalStateException if the maze has not been set or no valid
     *                               spawn cell exists
     */
    protected Position selectSpawn() {
        if (maze == null) {
            throw new IllegalStateException("Maze must be set before spawning");
        }

        Position entrance = maze.getEntrance();

        List<Position> candidates = new ArrayList<>();
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                Position pos = new Position(x, y);
                Cell cell = maze.getCell(pos);
                if (cell.allowsEnemy() && !pos.equals(entrance) && !taken.contains(pos)) {
                    candidates.add(pos);
                }
            }
        }

        if (candidates.isEmpty()) {
            throw new IllegalStateException("No valid spawn cells available");
        }

        int minDist = getMinSpawnDistance();
        int maxDist = getMaxSpawnDistance();

        List<Position> inBand = new ArrayList<>();
        for (Position pos : candidates) {
            int dist = entrance.getManhattanDistance(pos);
            if (dist >= minDist && dist <= maxDist) {
                inBand.add(pos);
            }
        }

        List<Position> pool = inBand.isEmpty() ? candidates : inBand;
        return pool.get(randomizer.nextInt(pool.size()));
    }

    /**
     * Returns the minimum Manhattan distance from the entrance for this
     * factory's spawn band.
     *
     * @return the minimum spawn distance
     */
    protected abstract int getMinSpawnDistance();

    /**
     * Returns the maximum Manhattan distance from the entrance for this
     * factory's spawn band.
     *
     * @return the maximum spawn distance
     */
    protected abstract int getMaxSpawnDistance();
}
