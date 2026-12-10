package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.cells.*;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


class MazeTest {

    private final Position entrance = new Position(1, 1);
    private final Position exit = new Position(6, 6);
    private final Position loophole1 = new Position(2, 2);
    private final Position loophole2 = new Position(5, 5);

    // 8x8 maze walls on the border, floor inside, one entrance, one exit, one loophole pair
    private Maze buildMaze() {
        Cell[][] grid = new Cell[8][8];

        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Position pos = new Position(x, y);

                if (x == 0 || y == 0 || x == 7 || y == 7) {
                    grid[x][y] = new Wall(pos);
                }
                else {
                    grid[x][y] = new Floor(pos);
                }
            }
        }

        grid[1][1] = new Entrance(entrance);
        grid[6][6] = new Exit(exit);
        grid[2][2] = new Loophole(loophole1, loophole2);
        grid[5][5] = new Loophole(loophole2, loophole1);

        return new Maze(8, 8, grid, entrance, List.of(exit), Map.of(loophole1, loophole2, loophole2, loophole1));
    }


    @Test
    @DisplayName("the maze return its size, entrance and exits")
    void testSizeEntranceAndExits() {
        Maze maze = buildMaze();

        assertEquals(8, maze.getWidth());
        assertEquals(8, maze.getHeight());
        assertEquals(entrance, maze.getEntrance());
        assertEquals(List.of(exit), maze.getExits());
    }

    @Test
    @DisplayName("getCell returns the cell at a position and throws exception if outside the grid")
    void testGetCell() {
        Maze maze = buildMaze();

        assertEquals(CellType.ENTRANCE, maze.getCell(entrance).getType());
        assertEquals(CellType.WALL, maze.getCell(new Position(0, 0)).getType());

        assertThrows(IllegalArgumentException.class, () -> maze.getCell(new Position(-1, 0)));  //outside
        assertThrows(IllegalArgumentException.class, () -> maze.getCell(new Position(8, 0)));
    }

    @Test
    @DisplayName("isWalkable is true on floor and entrance, false on walls and outside the grid")
    void testIsWalkable() {
        Maze maze = buildMaze();

        assertTrue(maze.isWalkable(new Position(3, 3)));    //floor
        assertTrue(maze.isWalkable(entrance));

        assertFalse(maze.isWalkable(new Position(0, 0)));   //wall
        assertThrows(IllegalArgumentException.class, () -> maze.isWalkable(new Position(-1, 0)));     //outside
    }

    @Test
    @DisplayName("getLoopholePartner returns the other end or null if the cell is not a loophole")
    void testGetLoopholePartner() {
        Maze maze = buildMaze();

        assertEquals(loophole2, maze.getLoopholePartner(loophole1));
        assertNull(maze.getLoopholePartner(entrance));
    }
}