package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Entrance;
import com.alexu.cse223.labyrinth.domain.model.Exit;
import com.alexu.cse223.labyrinth.domain.model.Floor;
import com.alexu.cse223.labyrinth.domain.model.Loophole;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Wall;
import com.alexu.cse223.labyrinth.domain.model.Well;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapts a plain text into a maze.
 */
public class TextMazeAdapter implements MazeFormatAdapter {

    /**
     * Parses text into a maze.
     *
     * @param source a string representing the maze rows
     * @return valid maze
     * @throws IllegalArgumentException if source is not a valid text maze
     */
    @Override
    public Maze load(Object source){
        if (!(source instanceof String text) || text.isBlank()){
            throw new IllegalArgumentException("Text maze source must not be empty");
        }

        List<String> lines = text.stripTrailing().lines().toList();

        int height = lines.size();
        int width = lines.get(0).length();

        for (int y = 0; y < height; y++){
            if (lines.get(y).length() != width){
                throw new IllegalArgumentException("Row " + y + " length does not match width " + width);
            }
        }

        MazeBuilder builder = new MazeBuilder().setDimensions(width, height);
        Map<Character, Position> unpaired = new HashMap<>();

        for (int x = 0; x < width; x++){
            for (int y = 0; y < height; y++){
                char ch = lines.get(y).charAt(x);
                Position pos = new Position(x, y);

                if (Character.isDigit(ch)) {
                    addLoophole(builder, unpaired, ch, pos);
                }
                else{
                    builder.setCell(createCell(ch, pos));
                }
            }
        }

        if (!unpaired.isEmpty()){
            throw new IllegalArgumentException("Loophole without a partner: " + unpaired.keySet());
        }

        return builder.build();
    }


    static Cell createCell(char ch, Position pos){
        if ( (ch == '#') || (ch >= '\u2500' && ch <= '\u257F') ){      // walls can be # or unicode lines
            return new Wall(pos);
        }

        switch (ch) {
            case ' ':
            case '.':
                return new Floor(pos); // path can be space or .

            case 'S':
                return new Entrance(pos);

            case 'E':
                return new Exit(pos);

            case 'W':
                return new Well(pos);

            default:
                throw new IllegalArgumentException("Unknown cell symbol: " + ch);
        }
    }

    // first occurrence waits in the Map<> and second occurrence pairs both ends
    private void addLoophole(MazeBuilder builder, Map<Character, Position> unpaired, char digit, Position pos){
        Position other = unpaired.remove(digit);

        if (other == null){
            unpaired.put(digit, pos);       //add it to the map if not paired
            return;
        }

        builder.setCell(new Loophole(pos, other));
        builder.setCell(new Loophole(other, pos));
        builder.addLoopholePair(pos, other);
    }
}