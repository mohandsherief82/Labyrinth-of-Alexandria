package com.alexu.cse223.labyrinth.adapter;

import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility for writing generated mazes to text/JSON files.
 */
public final class MazeFileGenerator {

    private MazeFileGenerator() {
    }

    /**
     * Generates two mazes and saves them in text and JSON formats.
     *
     * @param args command-line arguments (not used)
     * @throws IOException if a generated maze cannot be saved
     */
    public static void main(String[] args) throws IOException {
        MazeGenerator generator = new MazeGenerator(new SeededRandomSource(0L));

        Maze firstMaze = generator.generate(42L, 27, 27);
        Maze secondMaze = generator.generate(125L, 40, 40);

        saveTextMaze(firstMaze, getMazeDirectory().resolve("maze1.txt"));
        saveJsonMaze(secondMaze, getMazeDirectory().resolve("maze2.json"));
    }

    /**
     * Finds the project level mazes folder.
     *
     * @return the mazes folder path
     */
    public static Path getMazeDirectory() {
        Path current = Path.of("").toAbsolutePath();

        while (current != null) {
            if (Files.isDirectory(current.resolve("server"))
                    && Files.isDirectory(current.resolve("client"))) {
                return current.resolve("mazes");
            }

            current = current.getParent();
        }

        return Path.of("").toAbsolutePath().resolve("mazes");
    }

    /**
     * Saves an existing maze as a text file.
     *
     * @param maze the maze to save
     * @param path destination file
     * @throws IOException if the maze cannot be saved
     */
    public static void saveTextMaze(Maze maze, Path path) throws IOException {
        Files.createDirectories(path.getParent());

        Map<Position, Character> loopholes = new HashMap<>();
        int pairNumber = 0;

        for (Map.Entry<Position, Position> entry : maze.getLoopholePairs().entrySet()) {
            Position first = entry.getKey();
            Position second = entry.getValue();

            if (isSort(first, second)) {
                char digit = (char) ('0' + pairNumber);

                loopholes.put(first, digit);
                loopholes.put(second, digit);
                pairNumber++;
            }
        }

        List<String> rows = new ArrayList<>();

        for (int y = 0; y < maze.getHeight(); y++) {
            StringBuilder row = new StringBuilder();

            for (int x = 0; x < maze.getWidth(); x++) {
                Position position = new Position(x, y);
                Character digit = loopholes.get(position);

                if (digit != null) {
                    row.append(digit);
                } else {
                    row.append(getSymbol(maze.getCell(position).getType()));
                }
            }

            rows.add(row.toString());
        }

        Files.write(path, rows);
    }

    /**
     * Saves an existing maze as a JSON file.
     *
     * @param maze the maze to save
     * @param path destination file
     * @throws IOException if the maze cannot be saved
     */
    public static void saveJsonMaze(Maze maze, Path path) throws IOException {
        Files.createDirectories(path.getParent());

        StringBuilder json = new StringBuilder();

        json.append("{\n");
        json.append("  \"width\": ").append(maze.getWidth()).append(",\n");
        json.append("  \"height\": ").append(maze.getHeight()).append(",\n");
        json.append("  \"rows\": [\n");

        for (int y = 0; y < maze.getHeight(); y++) {
            StringBuilder row = new StringBuilder();

            for (int x = 0; x < maze.getWidth(); x++) {
                CellType type = maze.getCell(new Position(x, y)).getType();

                if (type == CellType.LOOPHOLE) {
                    row.append('.');
                } else {
                    row.append(getSymbol(type));
                }
            }

            json.append("    \"").append(row).append("\"");

            if (y < maze.getHeight() - 1) {
                json.append(",");
            }

            json.append("\n");
        }

        json.append("  ],\n");
        json.append("  \"loopholes\": [\n");

        List<String> pairs = new ArrayList<>();

        for (Map.Entry<Position, Position> entry : maze.getLoopholePairs().entrySet()) {
            Position first = entry.getKey();
            Position second = entry.getValue();

            if (isSort(first, second)) {
                String pair = "    {\"a\":{\"x\":" + first.getX()
                        + ",\"y\":" + first.getY()
                        + "},\"b\":{\"x\":" + second.getX()
                        + ",\"y\":" + second.getY() + "}}";

                pairs.add(pair);
            }
        }

        for (int i = 0; i < pairs.size(); i++) {
            json.append(pairs.get(i));

            if (i < pairs.size() - 1) {
                json.append(",");
            }

            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}\n");

        Files.writeString(path, json.toString());
    }

    private static boolean isSort(Position first, Position second) {
        return first.getX() < second.getX() || (first.getX() == second.getX() && first.getY() < second.getY());
    }

    private static char getSymbol(CellType type) {
        switch (type) {
            case WALL:
                return '#';
            case FLOOR:
                return '.';
            case ENTRANCE:
                return 'S';
            case EXIT:
                return 'E';
            case WELL:
                return 'W';
            default:
                throw new IllegalArgumentException("Unsupported cell type: " + type);
        }
    }
}
