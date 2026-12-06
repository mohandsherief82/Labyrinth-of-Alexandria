package com.alexu.cse223.labyrinth.api.dto;

/**
 * Immutable 2D grid coordinate returned and accepted by the REST API.
 *
 * @param x     horizontal column index
 * @param y     vertical row index
 */
public record PositionDto(int x, int y) {
}
