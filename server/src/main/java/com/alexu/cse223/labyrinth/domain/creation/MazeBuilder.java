package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.cells.*;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/** Builds a maze step by step and validates all structural and reachability rules. */
public class MazeBuilder {
    private int width;
    private int height;
    private Cell[][] cells;
    private final Map<Position, Position> loopholePairs = new HashMap<>();

    /**
     * Sets the grid size and creates an empty grid of cells.
     *
     * @param w number of columns (between 8 and 40)
     * @param h number of rows (between 8 and 40)
     * @return this builder
     * @throws IllegalArgumentException if w or h is outside 8-40
     */
    public MazeBuilder setDimensions(int w, int h) {
        if (w < 8 || w > 40 || h < 8 || h > 40) {
            throw new IllegalArgumentException("Maze size must be between 8 and 40, got: (" + w + "x" + h + ")");
        }

        this.width = w;
        this.height = h;
        this.cells = new Cell[w][h];

        return this;
    }

    /**
     * Places cell at its own position on the grid.
     *
     * @param cell the cell to place
     * @return this builder
     * @throws IllegalArgumentException if the cell's position is outside the grid
     */
    public MazeBuilder setCell(Cell cell) {
        Position pos = cell.getPosition();

        if (!isInside(pos.getX(), pos.getY())) {
            throw new IllegalArgumentException("Cell outside the grid: " + pos);
        }

        cells[pos.getX()][pos.getY()] = cell;

        return this;
    }

    /**
     * Links two loophole positions as a pair.
     *
     * @param a the first loophole position
     * @param b the second loophole position
     * @return this builder
     * @throws IllegalArgumentException if a equals b or either is already paired
     */
    public MazeBuilder addLoopholePair(Position a, Position b) {
        if (a.equals(b) || loopholePairs.containsKey(a) || loopholePairs.containsKey(b)) {
            throw new IllegalArgumentException("Loopholes must be different and not already paired: (" + a + ", " + b + ")");
        }

        loopholePairs.put(a, b);
        loopholePairs.put(b, a);

        return this;
    }

    /**
     * Connects all enemy accessible areas by breaking only the walls needed.
     */
    public MazeBuilder connectEnemyRegions() {
        Position entrance = findEntrance();

        while (true) {
            boolean[][] reachable = findEnemyReachable(entrance);

            if (allEnemyCellsReached(reachable)) {
                return this;
            }

            List<Position> walls = findWallsinPath(entrance, reachable);

            if (walls.isEmpty()) {
                throw new IllegalStateException("Cannot connect areas");
            }

            for (Position wall : walls) {
                setCell(new Floor(wall));
            }
        }
    }


    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /**
     * Checks whether the cell at the given position is walkable.
     *
     * @param pos the position to check
     * @return true if the cell is walkable
     */
    public boolean isWalkable(Position pos) {
        return isInside(pos.getX(), pos.getY())
                && cells[pos.getX()][pos.getY()].isWalkable();
    }

    /**
     * Validates all maze rules and constructs the maze.
     *
     * @return the maze
     * @throws IllegalStateException if entrance/exit rules or reachability fail
     */
    public Maze build() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (cells[x][y] == null) {
                    throw new IllegalStateException("Missing cell at " + new Position(x, y));
                }
            }
        }

        Position entrance = findEntrance();
        List<Position> exits = checkExits(entrance);

        return new Maze(width, height, cells, entrance, exits, loopholePairs);
    }

    private Position findEntrance() {
        Position entrance = null;
        int count = 0;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (cells[x][y] instanceof Entrance) {
                    entrance = cells[x][y].getPosition();
                    count++;
                }
            }
        }

        if (count != 1) {
            throw new IllegalStateException("Maze needs exactly 1 ENTRANCE. found: " + count);
        }

        return entrance;
    }

    private List<Position> checkExits(Position entrance) {
        boolean[][] reachable = findReachable(entrance);
        boolean[][] enemyReachable = findEnemyReachable(entrance);
        List<Position> exits = new ArrayList<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (cells[x][y] instanceof Exit) {
                    Position exitPos = cells[x][y].getPosition();

                    if (!reachable[x][y]) {
                        throw new IllegalStateException("Exit not reachable from the entrance: " + exitPos);
                    }

                    exits.add(exitPos);
                }

                if (cells[x][y].allowsEnemy() && !enemyReachable[x][y]) {
                    throw new IllegalStateException("Enemy cannot reach cell: " + new Position(x, y));
                }
            }
        }

        if (exits.isEmpty()) {
            throw new IllegalStateException("Maze needs at least 1 EXIT");
        }

        return exits;
    }

    private boolean[][] findReachable(Position start) {
        boolean[][] visited = new boolean[width][height];
        Queue<Position> queue = new ArrayDeque<>();

        visited[start.getX()][start.getY()] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            for (Direction d : Direction.values()) {
                int x = current.getX() + d.dx();
                int y = current.getY() + d.dy();

                if (isInside(x, y) && !visited[x][y] && cells[x][y].isWalkable()) {
                    visited[x][y] = true;
                    queue.add(cells[x][y].getPosition());
                }
            }
        }

        return visited;
    }

    private boolean[][] findEnemyReachable(Position start) {
        boolean[][] visited = new boolean[width][height];
        Queue<Position> queue = new ArrayDeque<>();

        visited[start.getX()][start.getY()] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            for (Direction d : Direction.values()) {
                int x = current.getX() + d.dx();
                int y = current.getY() + d.dy();

                if (isInside(x, y) && !visited[x][y] && cells[x][y].allowsEnemy()) {
                    visited[x][y] = true;
                    queue.add(cells[x][y].getPosition());
                }
            }
        }

        return visited;
    }


    private boolean allEnemyCellsReached(boolean[][] reachable) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (cells[x][y].allowsEnemy() && !reachable[x][y]) {
                    return false;
                }
            }
        }

        return true;
    }


    private List<Position> findWallsinPath(Position entrance, boolean[][] reachable) {

        boolean[][] visited = new boolean[width][height];
        Position[][] previous = new Position[width][height];    // array to reconstruct the path
        Queue<Position> queue = new ArrayDeque<>();

        visited[entrance.getX()][entrance.getY()] = true;
        queue.add(entrance);

        Position target = null;

        while (!queue.isEmpty() && target == null) {
            Position current = queue.poll();

            for (Direction d : Direction.values()) {
                int x = current.getX() + d.dx();
                int y = current.getY() + d.dy();

                if (!isInside(x, y) || visited[x][y]) {
                    continue;
                }

                if (cells[x][y] instanceof Wall) {
                    if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {    //boarder so skip
                        continue;
                    }

                    visited[x][y] = true;
                    previous[x][y] = current;
                    queue.add(new Position(x, y));
                }
                else if (cells[x][y].allowsEnemy()) {
                    visited[x][y] = true;
                    previous[x][y] = current;

                    if (!reachable[x][y]) {
                        target = new Position(x, y);    // a cell that allowsEnemy but isn't reachable so we save it and break
                        break;
                    }

                    queue.add(new Position(x, y));      // reachable cell visit it and continue
                }
            }
        }

        List<Position> walls = new ArrayList<>();

        while (target != null && previous[target.getX()][target.getY()] != null) {
            if (cells[target.getX()][target.getY()] instanceof Wall) {
                walls.add(target);              // use previous to reconstruct the path (starting from target) and add all walls in this path
            }

            target = previous[target.getX()][target.getY()];
        }

        return walls;
    }

    private boolean isInside(int x, int y) {
        return ((x >= 0) && (x < width)) && ((y >= 0) && (y < height));
    }
}
