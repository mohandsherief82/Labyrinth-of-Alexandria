package com.alexu.cse223.labyrinth.api.dto;

/**
 * Request payload for saving a game session via {@code POST /api/games/{id}/save}.
 *
 * @param saveName user-specified name for this saved session; must not be {@code null},
 *                 must be between 5 and 30 characters, and contain only letters,
 *                 digits, and spaces
 */
public record SaveGameRequest(String saveName) {
}