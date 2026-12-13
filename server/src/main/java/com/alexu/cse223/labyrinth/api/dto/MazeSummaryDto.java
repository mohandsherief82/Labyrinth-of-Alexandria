package com.alexu.cse223.labyrinth.api.dto;

/**
 * Summary metadata for a maze available in the catalogue, returned by {@code GET /api/mazes}.
 *
 * @param id     unique maze identifier used when starting a game
 * @param width  number of columns in the maze grid (8 &le; width &le; 40)
 * @param height number of rows in the maze grid (8 &le; height &le; 40)
 * @param numExits         number of exits in the maze
 * @param numLoopHolePairs number of loophole pairs in the maze
 */
public record MazeSummaryDto(
        String id,
        int width,
        int height,
        int numExits,
        int numLoopHolePairs
) {
}
