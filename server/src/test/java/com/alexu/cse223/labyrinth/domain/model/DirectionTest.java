package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionTest {
    @Test
    @DisplayName("UP moves one cell up (dx = 0, dy = -1)")
    void testUp() {
        assertEquals(0, Direction.UP.dx());
        assertEquals(-1, Direction.UP.dy());
    }

    @Test
    @DisplayName("DOWN moves one cell down (dx = 0, dy = 1)")
    void testDown() {
        assertEquals(0, Direction.DOWN.dx());
        assertEquals(1, Direction.DOWN.dy());
    }

    @Test
    @DisplayName("LEFT moves one cell left (dx = -1, dy = 0)")
    void testLeft() {
        assertEquals(-1, Direction.LEFT.dx());
        assertEquals(0, Direction.LEFT.dy());
    }

    @Test
    @DisplayName("RIGHT moves one cell right (dx = 1, dy = 0)")
    void testRight() {
        assertEquals(1, Direction.RIGHT.dx());
        assertEquals(0, Direction.RIGHT.dy());
    }
}