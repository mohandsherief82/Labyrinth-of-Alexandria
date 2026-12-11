package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.model.cells.Cell;
import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * An immutable (final) class that hold core data for maze that will never change
 * so instance can be shared safely by many game sessions.
 * Contains a fixed grid of cells, the entrance and the loophole pairs.
 */
public final class Maze implements MazeReader{
    /**
     * -- GETTER --
     *  Returns the number of columns.
     *
     * @return the maze width (between 8 and 40)
     */
    @Getter
    private final int width;
    /**
     * -- GETTER --
     *  Returns the number of rows.
     *
     * @return the grid height (between 8 and 40)
     */
    @Getter
    private final int height;
    private final Cell[][] cells;
    /**
     * -- GETTER --
     *  Returns the entrance of this maze.
     *
     * @return the entrance position
     */
    @Getter
    private final Position entrance;
    /**
     * -- GETTER --
     *  Returns a list of all exit positions in this maze.
     *
     * @return list of exit positions
     */
    @Getter
    private final List<Position> exits;
    @Getter
    private final Map<Position, Position> loopholePairs;

    /**
     * Constructs an immutable maze with its grid, entrance, exits and loophole pairs.
     *
     * @param width     the number of columns
     * @param height    the number of rows
     * @param cells     the 2D grid of cells
     * @param entrance  the position of entrance cell
     * @param exits     the list of all exit positions
     * @param loopholePairs     map from each loophole position to its paired partner
     */
    public Maze(int width, int height, Cell[][] cells, Position entrance, List<Position> exits, Map<Position, Position> loopholePairs){
        this.width = width;
        this.height = height;

        this.entrance = entrance;
        this.exits = List.copyOf(exits);

        this.loopholePairs = Map.copyOf(loopholePairs);
        this.cells = new Cell[width][];

        for (int x = 0; x < width; x++) {
            this.cells[x] = cells[x].clone();
        }
    }
    
    /**
     * Returns the cell at the given position.
     *
     * @param pos the position to look at
     * @return the cell at this position
     * @throws IllegalArgumentException if position is outside the maze
     */
    public Cell getCell(Position pos){
        if(!this.isInside(pos)){
            throw new IllegalArgumentException("Position outside the maze: " + pos);
        }

        return cells[pos.getX()][pos.getY()];
    }

    /**
     * Returns whether the given position is inside the maze and walkable.
     *
     * @param pos the position to check
     * @return true if inside the grid and the cell is walkable, false otherwise
     */
    @Override
    public boolean isWalkable(Position pos){
        return getCell(pos).isWalkable();
    }

    /**
     * Returns the paired partner position for a loophole cell.
     *
     * @param pos the loophole position
     * @return the partner position or null position is not a loophole
     */
    public Position getLoopholePartner(Position pos){
        return loopholePairs.get(pos);
    }

    /**
     * Checks if a position is inside the maze or not
     * @param pos {@code Position} to check
     * @return the status whether the position is inside the cell or not
     */
    public boolean isInside(Position pos){
        return ( pos != null && (pos.getX() >= 0) && (pos.getX() < width) ) && ( (pos.getY() >= 0) && (pos.getY() < height) );
    }
}
