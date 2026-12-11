package com.alexu.cse223.labyrinth.domain.model;

/**
 * A lightweight template describing how to procedurally generate a maze.
 * Instead of storing the full cell grid (which can be memory-intensive for
 * larger mazes), only the seed, width and height are kept. Because
 * {@link com.alexu.cse223.labyrinth.domain.creation.MazeGenerator} is
 * deterministic for a given seed, the same maze can be regenerated on demand.
 *
 * @param seed   the RNG seed used to generate the maze
 * @param width  number of columns (between 8 and 40)
 * @param height number of rows (between 8 and 40)
 */
public record MazeTemplate(long seed, int width, int height) {
}
