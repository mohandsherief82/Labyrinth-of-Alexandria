package com.alexu.cse223.labyrinth.domain.model;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompassTest {
    @Test
    @DisplayName("bearingDegrees returns 0 up, 90 right, 180 down and 270 left")
    void testBearingDegreesStraightDirections() {
        Position hero = new Position(5, 5);

        assertEquals(0.0, Compass.bearingDegrees(hero, new Position(5, 2)));    //above
        assertEquals(90.0, Compass.bearingDegrees(hero, new Position(8, 5)));   //right
        assertEquals(180.0, Compass.bearingDegrees(hero, new Position(5, 9)));  //below
        assertEquals(270.0, Compass.bearingDegrees(hero, new Position(1, 5)));  //left
    }

    @Test
    @DisplayName("bearingDegrees returns 45 for a target up and to the right")
    void testBearingDegreesDiagonal() {
        Position hero = new Position(5, 5);

        assertEquals(45.0, Compass.bearingDegrees(hero, new Position(8, 2)));
    }

    @Test
    @DisplayName("nearestExit returns the exit with the smallest straight-line distance")
    void testNearestExit() {
        Position hero = new Position(2, 2);
        Position farExit = new Position(10, 10);
        Position nearExit = new Position(3, 4);

        assertEquals(nearExit, Compass.nearestExit(hero, List.of(farExit, nearExit)));
    }
}