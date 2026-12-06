package com.alexu.cse223.labyrinth.api.dto;

/**
 * Summary metadata for a maze available in the catalogue, returned by {@code GET /api/mazes}.
 *
 * @param id     unique maze identifier used when starting a game
 * @param name   human-readable maze title for display in the setup screen
 * @param width  number of columns in the maze grid (8 &le; width &le; 40)
 * @param height number of rows in the maze grid (8 &le; height &le; 40)
 */
public record MazeSummaryDto(
        String id,
        String name,
        int width,
        int height
) {
}
