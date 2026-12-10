
package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.cells.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MazeBuilderTest {

    private MazeBuilder maze() {
        MazeBuilder builder = new MazeBuilder().setDimensions(8, 8);

        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Position pos = new Position(x, y);

                if (x == 0 || y == 0 || x == 7 || y == 7) {
                    builder.setCell(new Wall(pos));
                } else {
                    builder.setCell(new Floor(pos));
                }
            }
        }

        return builder;
    }

    @Test
    @DisplayName("Rejects dimensions smaller than 8 or greater than 40")
    void testBadDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder().setDimensions(7, 8));
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder().setDimensions(8, 41));
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder().setDimensions(7, 41));
    }

    @Test
    @DisplayName("Accepts minimum and maximum dimensions")
    void testValidDimensions() {
        assertDoesNotThrow(() -> new MazeBuilder().setDimensions(8, 8));
        assertDoesNotThrow(() -> new MazeBuilder().setDimensions(40, 40));
    }

    @Test
    @DisplayName("Rejects cells outside the maze")
    void testCellOutsideMaze() {
        MazeBuilder builder = new MazeBuilder().setDimensions(8, 8);

        assertThrows(IllegalArgumentException.class, () -> builder.setCell(new Floor(new Position(8, 2))));
        assertThrows(IllegalArgumentException.class, () -> builder.setCell(new Floor(new Position(2, 8))));
    }

    @Test
    @DisplayName("Rejects invalid loophole pairs")
    void testInvalidLoopholePairs() {
        MazeBuilder builder = new MazeBuilder().setDimensions(8, 8);

        Position first = new Position(2, 2);
        Position second = new Position(5, 5);
        Position third = new Position(4, 4);

        assertThrows(IllegalArgumentException.class, () -> builder.addLoopholePair(first, first));

        builder.addLoopholePair(first, second);

        assertThrows(IllegalArgumentException.class, () -> builder.addLoopholePair(first, third));
        assertThrows(IllegalArgumentException.class, () -> builder.addLoopholePair(third, second));
    }

    @Test
    @DisplayName("Rejects a maze without an entrance")
    void testMissingEntrance() {
        MazeBuilder builder = maze().setCell(new Exit(new Position(6, 6)));

        assertThrows(IllegalStateException.class, () -> builder.build());
    }

    @Test
    @DisplayName("Rejects a maze without an exit")
    void testMissingExit() {
        MazeBuilder builder = maze().setCell(new Entrance(new Position(1, 1)));

        assertThrows(IllegalStateException.class, () -> builder.build());
    }

    @Test
    @DisplayName("Rejects a maze with an unreachable walkable cell")
    void testUnreachableFloor() {
        MazeBuilder builder = maze()
                .setCell(new Entrance(new Position(1, 1)))
                .setCell(new Exit(new Position(6, 6)));

        builder.setCell(new Wall(new Position(4, 3)));
        builder.setCell(new Wall(new Position(4, 5)));
        builder.setCell(new Wall(new Position(3, 4)));
        builder.setCell(new Wall(new Position(5, 4)));

        assertThrows(IllegalStateException.class, () -> builder.build());
    }

    @Test
    @DisplayName("Builds a valid maze with paired loopholes")
    void testValidLoopholePair() {
        Position first = new Position(2, 2);
        Position second = new Position(5, 5);

        Maze maze = maze()
                .setCell(new Entrance(new Position(1, 1)))
                .setCell(new Exit(new Position(6, 6)))
                .setCell(new Loophole(first, second))
                .setCell(new Loophole(second, first))
                .addLoopholePair(first, second)
                .build();

        assertEquals(8, maze.getWidth());
        assertEquals(8, maze.getHeight());
    }

    @Test
    @DisplayName("Builds a valid maze")
    void testValidBuild() {
        Maze maze = maze()
                .setCell(new Entrance(new Position(1, 1)))
                .setCell(new Exit(new Position(6, 6)))
                .build();

        assertEquals(8, maze.getWidth());
        assertEquals(8, maze.getHeight());
        assertEquals(new Position(1, 1), maze.getEntrance());
        assertTrue(maze.getExits().contains(new Position(6, 6)));
    }
}
