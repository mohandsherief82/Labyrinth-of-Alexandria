package com.alexu.cse223.labyrinth.adapter;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.cells.Loophole;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextMazeAdapterTest {

    private final TextMazeAdapter adapter = new TextMazeAdapter();

    @Test
    @DisplayName("load parses valid text maze file with walls, wells and loophole pairs")
    void testLoadValidTextMaze(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("maze.txt");
        Files.writeString(file, """
                ##########
                #S.......#
                #........#
                #..1..W..#
                #........#
                #....1...#
                #.......E#
                ##########
                """);

        Maze maze = adapter.load(file);

        assertEquals(10, maze.getWidth());
        assertEquals(8, maze.getHeight());
        assertEquals(new Position(1, 1), maze.getEntrance());
        assertEquals(CellType.WALL, maze.getCell(new Position(0, 0)).getType());
        assertEquals(CellType.FLOOR, maze.getCell(new Position(2, 1)).getType());
        assertEquals(CellType.WELL, maze.getCell(new Position(6, 3)).getType());
        assertEquals(CellType.EXIT, maze.getCell(new Position(8, 6)).getType());
        assertTrue(maze.getCell(new Position(3, 3)) instanceof Loophole);
        assertEquals(new Position(5, 5), maze.getLoopholePartner(new Position(3, 3)));
    }

    @Test
    @DisplayName("load rejects non path, missing file, blank file and unpaired loophole inputs")
    void testLoadRejectsInvalidInputs(@TempDir Path tempDir) throws IOException {
        assertThrows(IllegalArgumentException.class, () -> adapter.load("not path"));       //not actual path
        assertThrows(IllegalArgumentException.class, () -> adapter.load(tempDir.resolve("missing.txt"))); // file doesn't exist

        // space and newline is considered empty by isBlank
        Path blank = tempDir.resolve("blank.txt");
        Files.writeString(blank, "   \n  ");
        assertThrows(IllegalArgumentException.class, () -> adapter.load(blank));

        // only 1 digit in the maze with no pair
        Path unpaired = tempDir.resolve("unpaired.txt");
        Files.writeString(unpaired, """
                ########
                #S.1...#
                #.....E#
                #......#
                #......#
                #......#
                #......#
                ########
                """);
        assertThrows(IllegalArgumentException.class, () -> adapter.load(unpaired));
    }
}
