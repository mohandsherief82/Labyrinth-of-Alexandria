package com.alexu.cse223.labyrinth.domain.creation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


class MazeSizeTest {
    @Test
    @DisplayName("fromDimensions classifies 8x8 as small, 20x20 as medium and 30x30 as large")
    void testFromDimensions() {
        assertEquals(MazeSize.SMALL, MazeSize.fromDimensions(8, 8));         //small: 8x8 - 13x13
        assertEquals(MazeSize.MEDIUM, MazeSize.fromDimensions(20, 20));      //medium: 14x14 - 27x27
        assertEquals(MazeSize.LARGE, MazeSize.fromDimensions(30, 30));       //large: 28x28 - 40x40
    }

    @Test
    @DisplayName("each size returns its own well, loophole pair and exit counts")
    void testSpecialCellsCounts() {
        assertEquals(1, MazeSize.SMALL.getWellCount());     //small: 1 well, 1 loophole, 1 exit
        assertEquals(1, MazeSize.SMALL.getLoopholePairs());
        assertEquals(1, MazeSize.SMALL.getExitCount());

        assertEquals(2, MazeSize.MEDIUM.getWellCount());    //medium: 2 well, 2 loophole, 1 exit
        assertEquals(2, MazeSize.MEDIUM.getLoopholePairs());
        assertEquals(1, MazeSize.MEDIUM.getExitCount());

        assertEquals(3, MazeSize.LARGE.getWellCount());    //large: 3 well, 3 loophole, 2 exit
        assertEquals(3, MazeSize.LARGE.getLoopholePairs());
        assertEquals(2, MazeSize.LARGE.getExitCount());
    }
}