package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.Level;

/**
 * Request payload for starting a new game session via {@code POST /api/games}.
 *
 * @param mazeId id of the maze to load or generate
 * @param level difficulty level
 * @param seed optional RNG seed for deterministic generation
 * @param width number of columns for a newly generated maze
 * @param height number of rows for a newly generated maze
 * @param ignoreId whether to ignore the maze id and generate a new maze
 */
public record StartGameRequestDto(
        String mazeId,
        Level level,
        Long seed,
        Integer width,
        Integer height,
        boolean ignoreId
) {
    /**
     * Creates a StartGameRequestDto with the given maze, level, and optional seed.
     *
     * @param mazeId the maze identifier
     * @param level  the difficulty level
     * @param seed   optional random seed
     */
    public StartGameRequestDto(String mazeId, Level level, Long seed) {
        this(mazeId, level, seed, null, null, false);
    }
}
