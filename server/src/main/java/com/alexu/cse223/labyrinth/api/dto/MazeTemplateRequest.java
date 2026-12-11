package com.alexu.cse223.labyrinth.api.dto;

/**
 * Request payload for saving a maze template via {@code POST /api/mazes/templates}.
 *
 * @param id     unique maze identifier used when starting a game
 * @param seed   the RNG seed used to generate the maze
 * @param width  number of columns (between 8 and 40)
 * @param height number of rows (between 8 and 40)
 */
public record MazeTemplateRequest(
        String id,
        long seed,
        int width,
        int height
) {
}
