package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.cells.*;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates deterministic solvable mazes using randomized DFS and a RandomSource.
 */
public class MazeGenerator {

    private final RandomSource random;

    /**
     * Creates a maze generator by the given random source.
     *
     * @param random deterministic random source used for making path and exit,entry and other special cells placement
     */
    public MazeGenerator(RandomSource random) {
        this.random = random;
    }

     /**
     * Generates a valid solvable maze of the requested dimensions.
     *
     * @param width  number of columns (between 8 and 40)
     * @param height number of rows (between 8 and 40)
     * @return a generated valid Maze
     */
    public Maze generate(int width, int height) {
        return generate(random.nextLong(), width, height);
    }

    /**
     * Generates a valid solvable maze of the requested dimensions using the
     * given seed. Because the generator is deterministic, the same seed always
     * produces the same maze layout.
     *
     * @param seed   the RNG seed for deterministic generation
     * @param width  number of columns (between 8 and 40)
     * @param height number of rows (between 8 and 40)
     * @return a generated valid Maze
     */
    public Maze generate(long seed, int width, int height) {
        MazeBuilder builder = new MazeBuilder().setDimensions(width, height);
        MazeSize size = MazeSize.fromDimensions(width, height); // size to determine number of wells,loopholes,exits

        RandomSource seeded = new SeededRandomSource(seed);
        boolean[][] walkable = new boolean[width][height];

        makePath(1, 1, width, height, walkable, seeded);

        List<Position> openBorder = findBorderGates(width, height, walkable);   //find border to place exit and enterance

        Position entrance = pickEntrance(openBorder, seeded);
        List<Position> exits = pickFarthestExits(openBorder, entrance, size.getExitCount());

        List<Position> openFloors = new ArrayList<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Position pos = new Position(x, y);
                Cell cell;

                if (pos.equals(entrance)) { cell = new Entrance(pos); }
                else if (exits.contains(pos)) { cell = new Exit(pos); }

                else if (walkable[x][y]) {
                    cell = new Floor(pos);
                    openFloors.add(pos);
                }

                else { cell = new Wall(pos); }

                builder.setCell(cell);
            }
        }

        placeWellsAndLoopholes(builder, openFloors, size, seeded);

        builder.connectEnemyRegions();      // break walls so enemy can reach any cell

        return builder.build();
    }

    private void makePath(int x, int y, int width, int height, boolean[][] walkable, RandomSource seeded) {
        walkable[x][y] = true;

        Direction[] dirs = Direction.values();
        shuffleDirections(dirs, seeded);

        for (Direction dir : dirs) {
            int nx = x + dir.dx() * 2;      //move 2 steps to make a path of width 1 and leave walls between
            int ny = y + dir.dy() * 2;

            boolean insideGrid = (nx > 0) && (nx < width - 1) && (ny > 0) && (ny < height - 1);

            if (insideGrid && !walkable[nx][ny]) {          // no loops are allowed so no 2 paths join (before breaking walls)
                walkable[x + dir.dx()][y + dir.dy()] = true;    // the cell between them
                makePath(nx, ny, width, height, walkable, seeded);
            }
        }
    }

    private void shuffleDirections(Direction[] dirs, RandomSource seeded) {
        for (int i = dirs.length - 1; i > 0; i--) {
            int randIndex = seeded.nextInt(i + 1);

            Direction temp = dirs[i];
            dirs[i] = dirs[randIndex];
            dirs[randIndex] = temp;
        }
    }

    private List<Position> findBorderGates(int width, int height, boolean[][] walkable) {
        List<Position> openBorder = new ArrayList<>();

        for (int x = 1; x < width - 1; x++) {
            if (walkable[x][1]) {
                openBorder.add(new Position(x, 0));
            }

            if (walkable[x][height - 2]) {
                openBorder.add(new Position(x, height - 1));
            }
        }

        for (int y = 1; y < height - 1; y++) {
            if (walkable[1][y]) {
                openBorder.add(new Position(0, y));
            }

            if (walkable[width - 2][y]) {
                openBorder.add(new Position(width - 1, y));
            }
        }

        return openBorder;
    }

    private Position pickEntrance(List<Position> openBorder, RandomSource seeded) {
        return openBorder.get(seeded.nextInt(openBorder.size()));
    }

    private List<Position> pickFarthestExits(List<Position> openBorder, Position entrance, int exitCount) {
        Position farthest = null;
        Position secondFarthest = null;

        int maxDist = -1;
        int secondMaxDist = -1;

        for (Position pos : openBorder) {
            if (pos.equals(entrance)) {
                continue;
            }

            int dist = entrance.getManhattanDistance(pos);

            if (dist > maxDist) {
                secondFarthest = farthest;
                secondMaxDist = maxDist;
                farthest = pos;
                maxDist = dist;
            }
            else if (dist > secondMaxDist) {
                secondFarthest = pos;
                secondMaxDist = dist;
            }
        }

        List<Position> exits = new ArrayList<>();
        exits.add(farthest);

        if (exitCount == 2) {
            exits.add(secondFarthest);
        }

        return exits;
    }

    /**
     * Places wells and loopholes randomly on all available floors.
     */
    private void placeWellsAndLoopholes(MazeBuilder builder, List<Position> openFloors, MazeSize size, RandomSource seeded) {
        for (int i = 0; i < size.getWellCount() && !openFloors.isEmpty(); i++) {
            builder.setCell(new Well(takeRandomFloor(openFloors, seeded)));
        }

        for (int i = 0; i < size.getLoopholePairs() && openFloors.size() >= 2; i++) {
            Position a = takeRandomFloor(openFloors, seeded);
            Position b = takeRandomFloor(openFloors, seeded);

            builder.setCell(new Loophole(a, b));
            builder.setCell(new Loophole(b, a));
            builder.addLoopholePair(a, b);
        }
    }

    private Position takeRandomFloor(List<Position> openFloors, RandomSource seeded) {
        return openFloors.remove(seeded.nextInt(openFloors.size()));
    }
}
