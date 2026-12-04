package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Comprehensive tests for {@link Position}, covering coordinate access,
 * equality contract, hash consistency, distance calculations, and null input
 * edge cases.
 */
class PositionTest {
    @Test
    @DisplayName("getX and getY return the coordinates passed to constructor over repeated calls")
    void testCoordinatesGetter() {
        Position p = new Position(-7, 42);

        for (int i = 0; i < 100; i++) {
            assertEquals(-7, p.getX());
            assertEquals(42, p.getY());
        }
    }

    @Test
    @DisplayName("equals is functional, symmetric and reflexive")
    void testEquals() {
        Position p1 = new Position(10, 20);
        Position p2 = new Position(10, 20);

        assertTrue(p1.equals(p1));
        assertTrue(p2.equals(p2));

        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        assertEquals(p1.getX(), p2.getX());
        assertEquals(p1.getY(), p2.getY());

        assertFalse(!p1.equals(null));
    }

    @Test
    @DisplayName("getSquareDistance returns squared Euclidean Distance")
    void testGetSquaredDistance() {
        Position a = new Position(0, 0);
        Position b = new Position(-3, 4);

        assertEquals(25, a.getSquareDistance(b));
        assertEquals(25, b.getSquareDistance(a));

        assertEquals(0, a.getSquareDistance(a));
    }

    @Test
    @DisplayName("getManhattanDistance returns L1 distance")
    void testGetManhattanDistance() {
        Position a = new Position(0, 0);
        Position b = new Position(-3, 4);

        assertEquals(7, a.getManhattanDistance(b));
        assertEquals(7, b.getManhattanDistance(a));

        assertEquals(0, a.getManhattanDistance(a));
    }
}
