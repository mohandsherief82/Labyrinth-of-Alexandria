package com.alexu.cse223.labyrinth.adapter;

import com.alexu.cse223.labyrinth.adapter.JsonMazeAdapter;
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

class JsonMazeAdapterTest {

    private final JsonMazeAdapter adapter = new JsonMazeAdapter();

    @Test
    @DisplayName("load parses valid JSON maze file with loopholes")
    void testLoadValidJsonMaze(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("maze.json");
        Files.writeString(file, """
                {
                  "width": 8,
                  "height": 8,
                  "rows": [
                    "########",
                    "#S.....#",
                    "#......#",
                    "#......#",
                    "#......#",
                    "#......#",
                    "#.....E#",
                    "########"
                  ],
                  "loopholes": [
                    { "a": { "x": 2, "y": 2 }, "b": { "x": 5, "y": 5 } }
                  ]
                }
                """);

        Maze maze = adapter.load(file);

        assertEquals(8, maze.getWidth());
        assertEquals(8, maze.getHeight());
        assertEquals(new Position(1, 1), maze.getEntrance());
        assertTrue(maze.getCell(new Position(2, 2)) instanceof Loophole);
        assertEquals(new Position(5, 5), maze.getLoopholePartner(new Position(2, 2)));
    }

    @Test
    @DisplayName("load rejects non path, missing file and non JSON file inputs")
    void testLoadRejectsInvalidInputs(@TempDir Path tempDir) throws IOException {
        assertThrows(IllegalArgumentException.class, () -> adapter.load("not path"));    //not actual path
        assertThrows(IllegalArgumentException.class, () -> adapter.load(tempDir.resolve("missing.json")));  // file doesn't exist

        Path notJson = tempDir.resolve("bad.json");
        Files.writeString(notJson, "this is not json");
        assertThrows(IllegalArgumentException.class, () -> adapter.load(notJson));      // file content isn't JSON
    }
}
