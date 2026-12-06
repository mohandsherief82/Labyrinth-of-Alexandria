package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Adapter interface for loading a maze from different external formats.
 */
public interface MazeFormatAdapter {

    /**
     * Loads and validates a maze from the given source.
     *
     * @param source the maze input (raw text or JSON)
     * @return the maze
     * @throws IllegalArgumentException if source is invalid
     */
    Maze load(Object source);
}