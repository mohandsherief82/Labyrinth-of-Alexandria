
package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.model.cells.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MazeGeneratorTest {

    @Test
    @DisplayName("Generates the same maze with the same random seed")
    void testDeterministic() {
        Maze first = new MazeGenerator(new SeededRandomSource(42L)).generate(12, 12);
        Maze second = new MazeGenerator(new SeededRandomSource(42L)).generate(12, 12);

        assertEquals(first.getWidth(), second.getWidth());
        assertEquals(first.getHeight(), second.getHeight());

        for (int x = 0; x < first.getWidth(); x++) {
            for (int y = 0; y < first.getHeight(); y++) {
                Position pos = new Position(x, y);

                assertEquals(first.getCell(pos).getClass(), second.getCell(pos).getClass());
            }
        }
    }

    @Test
    @DisplayName("Rejects dimensions outside the allowed range")
    void testWrongDimensions() {
        MazeGenerator generator = new MazeGenerator(new SeededRandomSource(42L));

        assertThrows(IllegalArgumentException.class, () -> generator.generate(7, 8));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(8, 41));
    }

    @Test
    @DisplayName("Generates a maze with the requested dimensions")
    void testGeneratedDimensions() {
        Maze maze = new MazeGenerator(new SeededRandomSource(42L)).generate(12, 12);

        assertEquals(12, maze.getWidth());
        assertEquals(12, maze.getHeight());
    }

    @Test
    @DisplayName("Generates exactly one entrance and at least one exit")
    void testGeneratedEntranceAndExits() {
        Maze maze = new MazeGenerator(new SeededRandomSource(42L)).generate(12, 12);

        int entrances = 0;

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (maze.getCell(new Position(x, y)) instanceof Entrance) {
                    entrances++;
                }
            }
        }

        assertEquals(1, entrances);
        assertNotNull(maze.getEntrance());
        assertFalse(maze.getExits().isEmpty());
    }


    @Test
    @DisplayName("Keeps every enemy accessible cell connected to the entrance")
    void testEnemyCellsAreConnected() {
        Maze maze = new MazeGenerator(new SeededRandomSource(42L)).generate(12, 12);

        boolean[][] visited = new boolean[maze.getWidth()][maze.getHeight()];
        Queue<Position> queue = new ArrayDeque<>();

        Position entrance = maze.getEntrance();
        visited[entrance.getX()][entrance.getY()] = true;
        queue.add(entrance);

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            for (Direction direction : Direction.values()) {
                Position next = new Position(
                        current.getX() + direction.dx(),
                        current.getY() + direction.dy()
                );

                int x = next.getX();
                int y = next.getY();

                if (x >= 0 && x < maze.getWidth() && y >= 0 && y < maze.getHeight()
                        && !visited[x][y] && maze.getCell(next).allowsEnemy()) {
                    visited[x][y] = true;
                    queue.add(next);
                }
            }
        }

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                if (maze.getCell(new Position(x, y)).allowsEnemy()) {
                    assertTrue(visited[x][y]);
                }
            }
        }
    }

    @Test
    @DisplayName("Factory spawn positions are always in the connected component reachable from the entrance")
    void testFactorySpawnPositionsAreReachable() {
        Maze maze = new MazeGenerator(new SeededRandomSource(42L)).generate(12, 12);

        // BFS from entrance over allowsEnemy cells to build the connected component
        boolean[][] reachable = new boolean[maze.getWidth()][maze.getHeight()];
        Queue<Position> queue = new ArrayDeque<>();

        Position entrance = maze.getEntrance();
        reachable[entrance.getX()][entrance.getY()] = true;
        queue.add(entrance);

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            for (Direction direction : Direction.values()) {
                Position next = new Position(
                        current.getX() + direction.dx(),
                        current.getY() + direction.dy()
                );

                int x = next.getX();
                int y = next.getY();

                if (x >= 0 && x < maze.getWidth() && y >= 0 && y < maze.getHeight()
                        && !reachable[x][y] && maze.getCell(next).allowsEnemy()) {
                    reachable[x][y] = true;
                    queue.add(next);
                }
            }
        }

        // Every factory-spawned position must be in the connected component
        LevelContentFactory factory = new EasyLevelFactory(42L);
        factory.setMaze(maze);

        for (int i = 0; i < 10; i++) {
            Enemy enemy = factory.createEnemy();
            Position pos = enemy.getPosition();
            assertTrue(reachable[pos.getX()][pos.getY()],
                "Enemy spawn at " + pos + " is not reachable from the entrance");
        }

        for (int i = 0; i < 10; i++) {
            Gem gem = factory.createGem();
            Position pos = gem.getLocation();
            assertTrue(reachable[pos.getX()][pos.getY()],
                "Gem spawn at " + pos + " is not reachable from the entrance");
        }
    }
}
