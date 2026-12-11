package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.Level;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Complete game state returned by start, get, move, and restart endpoints.
 * Carries only plain presentation data so the Angular client remains free of domain rules.
 *
 * @param gameId         unique identifier of the active or finished game session
 * @param state          lifecycle state ({@code IN_PROGRESS}, {@code WON}, or {@code LOST})
 * @param level          active difficulty level ({@code EASY}, {@code MEDIUM}, or {@code HARD})
 * @param width          number of columns in {@code grid}
 * @param height         number of rows in {@code grid}
 * @param cells          2D array {@code [row][col]} of cell types ({@code WALL}, {@code FLOOR}, {@code ENTRANCE}, {@code EXIT}, {@code WELL}, {@code LOOPHOLE})
 * @param heroPosition   hero's current {@link PositionDto}
 * @param enemyPositions current {@link PositionDto} list for all enemies
 * @param gemPositions   current {@link PositionDto} list for uncollected gems on the board
 * @param hud            latest {@link HudDto} data for the HUD component
 * @param events         events emitted during the last turn (empty on initial start)
 * @param elapsedTime    elapsed game time in milliseconds, populated only when a {@code Won} or {@code Lost} event is emitted
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GameStateDto(
        String gameId,
        String state,
        Level level,
        int width,
        int height,
        String[][] cells,
        PositionDto heroPosition,
        List<PositionDto> enemyPositions,
        List<PositionDto> gemPositions,
        HudDto hud,
        List<GameEventDto> events,
        Long elapsedTime
) {
}
