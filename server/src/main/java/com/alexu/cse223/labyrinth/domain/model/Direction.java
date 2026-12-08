package com.alexu.cse223.labyrinth.domain.model;

/**
 * Enum of the possible movement directions for the hero.
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Returns the horizontal change applied by this direction.
     *
     * @return the change in x-coordinate (-1 for left, 1 for right, 0 otherwise)
     */
    public int dx() {
        return dx;
    }

    /**
     * Returns the vertical change applied by this direction.
     *
     * @return the change in y-coordinate (-1 for up, 1 for down, 0 otherwise)
     */
    public int dy() {
        return dy;
    }
}
