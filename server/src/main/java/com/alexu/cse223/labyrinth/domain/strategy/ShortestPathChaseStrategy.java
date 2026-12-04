package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * {@link EnemyMovementStrategy} implementation for high-difficulty enemies that
 * tracks and chases {@code heroPosition} across the {@link Maze} using A*
 * search to find the shortest walkable route toward the hero.
 */
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    /**
     * Represents a candidate {@link Position} in the A* priority queue ordered
     * by estimated total cost {@code fScore = gScore + hScore}.
     *
     * @param position candidate grid cell along the chase path
     * @param fScore   estimated total movement cost from the enemy's position
     *                 through {@code position} to {@code heroPosition}
     */
    private record Node(Position position, int fScore) {}

    /**
     * Computes the immediate next {@link Position} for an enemy starting at
     * {@code currEnemyPosition} to move closer to {@code heroPosition} on the
     * given {@link Maze} using A* path expansion.
     *
     * @param currEnemyPosition current {@link Position} of the chasing enemy
     * @param maze              the {@link Maze} grid used to verify walkable cells
     * @param heroPosition      the target {@link Position} of the hero to pursue
     * @return the immediate next walkable {@link Position} toward {@code heroPosition},
     *         or {@code currEnemyPosition} if already at the hero or no path exists
     */
    @Override
    public Position nextMove(Position currEnemyPosition, Maze maze, Position heroPosition) {
        if (currEnemyPosition.equals(heroPosition)) {
            return currEnemyPosition;
        }

        Map<Position, Position> cameFrom = astar(currEnemyPosition, maze, heroPosition);

        if (!cameFrom.containsKey(heroPosition)) {
            return currEnemyPosition;
        }

        Position step = heroPosition;
        Position parent = cameFrom.get(step);

        while (parent != null && !parent.equals(currEnemyPosition)) {
            step = parent;
            parent = cameFrom.get(step);
        }

        return step;
    }

    /**
     * Runs A* search from {@code startPosition} toward {@code heroPosition} across
     * walkable cells of {@code maze}, recording predecessor links for each expanded
     * or discovered cell.
     *
     * @param startPosition starting {@link Position} of the chasing enemy
     * @param maze          the {@link Maze} grid used to verify walkable cells
     * @param heroPosition  the target {@link Position} of the hero to pursue
     * @return a map linking each reached {@link Position} to its predecessor
     *         {@link Position} along the best discovered path
     */
    private Map<Position, Position> astar(Position startPosition, Maze maze, Position heroPosition) {
        // Tracks candidate nodes awaiting expansion, ordered by lowest estimated total cost (fScore = gScore + hScore).
        PriorityQueue<Node> queue = new PriorityQueue<>(
                Comparator.comparingInt(Node::fScore)
        );

        Map<Position, Integer> gScores = new HashMap<>();
        Map<Position, Position> cameFrom = new HashMap<>();

        // Tracks positions whose shortest path has already been finalized and expanded so they are not re-expanded.
        Set<Position> visited = new HashSet<>();

        gScores.put(startPosition, 0);
        queue.add(new Node(startPosition, heuristic(startPosition, heroPosition)));

        while (!queue.isEmpty()) {
            Node currentNode = queue.poll();
            Position currentPos = currentNode.position();

            if (currentPos.equals(heroPosition)) {
                break;
            }

            if (!visited.add(currentPos)) {
                continue;
            }

            int currentG = gScores.get(currentPos);

            for (int[] direction : CARDINAL_DIRECTIONS) {
                int nextX = currentPos.getX() + direction[0];
                int nextY = currentPos.getY() + direction[1];
                Position candidate = new Position(nextX, nextY);

                if (!maze.isWalkable(candidate) || visited.contains(candidate)) {
                    continue;
                }

                int newG = currentG + 1;
                int knownG = gScores.getOrDefault(candidate, Integer.MAX_VALUE);

                if (newG < knownG) {
                    cameFrom.put(candidate, currentPos);
                    gScores.put(candidate, newG);

                    int fScore = newG + heuristic(candidate, heroPosition);

                    queue.add(new Node(candidate, fScore));
                }
            }
        }

        return cameFrom;
    }

    /**
     * Computes the Manhattan distance heuristic from {@code from} toward {@code to}.
     *
     * @param from current or candidate {@link Position}
     * @param to   target {@link Position}
     * @return Manhattan distance between {@code from} and {@code to}
     */
    private int heuristic(Position from, Position to) {
        return from.getManhattanDistance(to);
    }
}
