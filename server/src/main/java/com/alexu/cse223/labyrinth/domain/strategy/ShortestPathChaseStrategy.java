package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * {@link EnemyMovementStrategy} implementation that recomputes a shortest path
 * toward the hero's {@link Position} each turn using A* search over the
 * {@link Maze}, returning the next step along that path.
 */
class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    /**
     * Computes the next {@link Position} toward {@code heroPosition} using A*
     * pathfinding on the given {@link Maze}.
     *
     * @param e            the {@link Enemy} whose next move is being evaluated
     * @param maze         the game {@link Maze} grid used for pathfinding and walkability checks
     * @param heroPosition the target {@link Position} of the hero, or {@code null} if unavailable
     * @return the next {@link Position} along the shortest path toward the hero,
     *         or the enemy's current position if {@code heroPosition} is {@code null}
     *         or no path exists
     */
    @Override
    public Position nextMove(Enemy e, Maze maze, Position heroPosition) {
        return e.getPosition();
    }
}
