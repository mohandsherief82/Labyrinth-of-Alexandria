package com.alexu.cse223.labyrinth.api.dto;

/**
 * Request payload for advancing the hero by one turn via {@code POST /api/games/{id}/moves}.
 *
 * @param direction cardinal movement direction ({@code UP}, {@code DOWN}, {@code LEFT}, or {@code RIGHT})
 */
public record MoveRequestDto(String direction) {
}
