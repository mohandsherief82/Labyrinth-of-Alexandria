package com.alexu.cse223.labyrinth.adapter;

import java.io.IOException;
import java.nio.file.Path;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.model.cells.*;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Adapts a JSON into maze.
 */
public class JsonMazeAdapter implements MazeFormatAdapter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Parses JSON string into a maze.
     *
     * @param source JSON file with (width, height, rows and optional loopholes)
     * @return the maze
     * @throws IllegalArgumentException if soruce is invalid JSON or missing required fields
     */
    @Override
    public Maze load(Object source) {
        if (!(source instanceof Path path)) {
            throw new IllegalArgumentException("JSON maze source must be a path");
        }

        JsonNode root;
        try{
            root = objectMapper.readTree(path.toFile());
        }
        catch (IOException e) {
            throw new IllegalArgumentException("Can't read or parse JSON maze file", e);
        }

        int width = root.path("width").asInt();         //if it's missing from the JSON it will return 0 and setDimensions will handle it
        int height = root.path("height").asInt();
        JsonNode rows = root.path("rows");

        if (!rows.isArray() || rows.size() != height) {
            throw new IllegalArgumentException("Rows count must match height " + height);
        }
        
        MazeBuilder builder = new MazeBuilder().setDimensions(width, height);

        for (int y = 0; y < height; y++) {
            String row = rows.get(y).asText();

            if (row.length() != width) {
                throw new IllegalArgumentException("Row " + y + " length does not match width " + width);
            }

            for (int x = 0; x < width; x++) {
                builder.setCell(TextMazeAdapter.createCell(row.charAt(x), new Position(x, y)));
            }
        }

        JsonNode loopholes = root.get("loopholes");
        if (loopholes != null && loopholes.isArray()) {     //if loopholes is null then skip this that's why it's optional
            for (JsonNode pair : loopholes) {

                Position a = readPosition(pair.get("a"));
                Position b = readPosition(pair.get("b"));

                builder.setCell(new Loophole(a, b));
                builder.setCell(new Loophole(b, a));
                builder.addLoopholePair(a, b);
            }
        }

        return builder.build();
    }

    private Position readPosition(JsonNode node) {
        int x = node.get("x").asInt();
        int y = node.get("y").asInt();

        return new Position(x, y);
    }
}
