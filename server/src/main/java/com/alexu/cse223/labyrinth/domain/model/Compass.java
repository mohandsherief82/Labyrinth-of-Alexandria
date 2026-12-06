package com.alexu.cse223.labyrinth.domain.model;

import java.util.List;

/**
 * Calculates clockwise compass bearing angles (in degrees) for the HUD arrow.
 */
public final class Compass{
    /**
     * Returns the angle from one position to another.
     * 
     * @param from where we stand
     * @param to   where we want to look
     * @return degrees from 0 to 360 (0 = up, 90 = right, 180 = down, 270 = left)
     */
    public static double bearingDegrees(Position from, Position to){
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();

        double angle = Math.toDegrees(Math.atan2(dy, dx));
        
        // move clockwise as y inc going down, +90 to shift all angles by 90 (east at 90), +360 to handle negative angles
        return (angle + 90.0 + 360.0) % 360.0;
    }

    /**
     * Picks the exit that is closest in a straight line.
     *
     * @param from  the hero position
     * @param exits all exit positions of the maze
     * @return the closest exit
     */
    public static Position nearestExit(Position from, List<Position> exits) {
        Position best = exits.get(0);

        for (Position exit : exits) {
            if (squaredDistance(from, exit) < squaredDistance(from, best)) {
                best = exit;
            }
        }
        
        return best;
    }

    private static int squaredDistance(Position a, Position b) {
        int dx = a.getX() - b.getX();
        int dy = a.getY() - b.getY();

        return dx * dx + dy * dy;
    }
}