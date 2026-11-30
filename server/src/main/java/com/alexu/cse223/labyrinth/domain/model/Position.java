package com.alexu.cse223.labyrinth.domain.model;

/**
 * Represents a two-dimensional grid coordinate inside a {@link Maze}.
 */
public class Position {
    private int x;
    private int y;

    /**
     * Returns the horizontal ({@code x}) coordinate of this {@link Position}.
     *
     * @return the {@code x} coordinate
     */
    public int getX() {
        return this.x;
    }

    /**
     * Returns the vertical ({@code y}) coordinate of this {@link Position}.
     *
     * @return the {@code y} coordinate
     */
    public int getY() {
        return this.y;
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
}
