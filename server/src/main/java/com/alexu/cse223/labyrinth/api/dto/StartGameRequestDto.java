package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.Level;

/**
 * Request payload for starting a new game session via {@code POST /api/games}.
 *
 * @param playerName display name of the player starting the session
 * @param mazeId     id of the maze to load from the maze catalogue
 * @param level      difficulty level ({@code EASY}, {@code MEDIUM}, or {@code HARD})
 * @param seed       optional RNG seed for deterministic replay
 */
public record StartGameRequestDto(
        String playerName,
        String mazeId,
        Level level,
        Long seed
) {
}
