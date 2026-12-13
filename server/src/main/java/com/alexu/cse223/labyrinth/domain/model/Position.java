package com.alexu.cse223.labyrinth.domain.model;

import lombok.Getter;

/**
 * Represents a two-dimensional grid coordinate inside a {@link Maze}.
 */
@Getter
public class Position {
    /**
     * -- GETTER --
     *  Returns the horizontal (
     * ) coordinate of this
     * .
     *
     * @return the {@code x} coordinate
     */
    private final int x;
    /**
     * -- GETTER --
     *  Returns the vertical (
     * ) coordinate of this
     * .
     *
     * @return the {@code y} coordinate
     */
    private final int y;

    /**
     * Creates a new Position at the given coordinates.
     *
     * @param x the horizontal coordinate
     * @param y the vertical coordinate
     */
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Compares this {@link Position} to another object for coordinate equality.
     * Two {@link Position} instances are equal if and only if they have the same
     * {@code x} and {@code y} values.
     *
     * @param o the reference object with which to compare
     * @return {@code true} if {@code o} is a {@link Position} with equal {@code x}
     *         and {@code y} coordinates; {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Position other)) {
            return false;
        }

        return this.x == other.x && this.y == other.y;
    }

    /**
     * Computes the squared Euclidean distance between this {@link Position} and
     * the given {@link Position}, avoiding floating-point and square-root overhead.
     *
     * @param p the target {@link Position} to measure distance to
     * @return the squared distance {@code (x1 - x2)^2 + (y1 - y2)^2} between both positions
     * @throws NullPointerException if {@code p} is {@code null}
     */
    public int getSquareDistance(Position p) {
        int x = p.getX(), y = p.getY();

        int diffX = this.x - x, diffY = this.y - y;

        return diffX * diffX + diffY * diffY;
    }

    /**
     * Computes the Manhattan distance between this {@link Position} and the given
     * {@link Position} along orthogonal grid axes.
     *
     * @param p the target {@link Position} to measure distance to
     * @return the Manhattan distance {@code |x1 - x2| + |y1 - y2|} between both positions
     * @throws NullPointerException if {@code p} is {@code null}
     */
    public int getManhattanDistance(Position p) {
        int diffX = Math.abs(this.x - p.getX());
        int diffY = Math.abs(this.y - p.getY());

        return diffX + diffY;
    }

    /**
     * Returns a string representation of this {@link Position} in the form
     * {@code (x, y)}.
     *
     * @return a string like {@code (3, 5)}
     */
    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }

    /**
     * Returns a hash code value for this {@link Position} based on its
     * {@code x} and {@code y} coordinates.
     *
     * @return a hash code value for this position
     */
    @Override
    public int hashCode() {
        int result = Integer.hashCode(x);
        result = 31 * result + Integer.hashCode(y);
        return result;
    }

    /**
     * Gives the position one step away in the given direction. This position is not
     * changed. The result is not checked against any maze, so it may lie outside the
     * grid and the caller must check bounds, for example with the maze's width and
     * height.
     *
     * @param dir the direction to step in; must not be {@code null}
     * @return a new position next to this one
     * @throws NullPointerException if {@code dir} is {@code null}
     */
    public Position neighbor(Direction dir) {
        return new Position(this.x + dir.dx(), this.y + dir.dy());
    }
}
