package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.Level;

/**
 * Snapshot of the player's Heads-Up Display projected from domain events,
 * returned by {@code GET /api/games/{id}/hud} and embedded in {@link GameStateDto}.
 *
 * @param lives          remaining hero lives
 * @param position       hero's current {@link PositionDto} on the maze grid
 * @param turnNumber     total number of valid turns elapsed in the current session
 * @param compassBearing bearing in degrees toward the nearest exit (used to rotate the HUD compass arrow)
 * @param gemsCollected  number of gems gathered so far in the current session
 * @param level          active difficulty level ({@code EASY}, {@code MEDIUM}, or {@code HARD})
 */
public record HudDto(
        int lives,
        PositionDto position,
        int turnNumber,
        double compassBearing,
        int gemsCollected,
        Level level
) {
}
