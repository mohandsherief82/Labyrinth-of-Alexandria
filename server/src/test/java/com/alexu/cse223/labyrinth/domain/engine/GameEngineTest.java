
package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.model.cells.*;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GameEngineTest {

    @Mock
    EventPublisher publisher;

    @Mock
    Maze maze;

    @Mock
    RandomSource random;

    @Mock
    LevelContentFactory factory;

    @Mock
    EnemyMovementStrategy enemyStrategy;

    private GameSession createSession(Position start, int lives, double gemRate, int maxGems, Enemy... enemies) {
        when(maze.getWidth()).thenReturn(5);
        when(maze.getHeight()).thenReturn(5);
        when(maze.isInside(any(Position.class))).thenAnswer(call -> {
            Position p = call.getArgument(0);
            return p.getX() >= 0 && p.getY() >= 0 && p.getX() < 5 && p.getY() < 5;
        });
        when(maze.allowsEnemy(any(Position.class))).thenReturn(true);
        when(maze.getCell(any(Position.class))).thenAnswer(call -> new Floor(call.getArgument(0)));

        return new GameSession(maze, Level.EASY, random, new Hero(lives, start), maxGems, gemRate,
                enemies, 0, factory);
    }

    private GameEngine engine() {
        return new GameEngine(publisher);
    }

    @Test
    @DisplayName("rejects a null event publisher")
    void testNullPublisher() {
        assertThrows(NullPointerException.class, () -> new GameEngine(null));
    }

    @Test
    @DisplayName("moves the hero to the next position")
    void testMovesHero() {
        GameSession session = createSession(new Position(1, 1), 3, 0, 3);

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(new Position(2, 1), session.getHeroPos());
        assertEquals(1, session.getTurn());
        assertTrue(events.stream().anyMatch(event -> event instanceof Moved));
        assertFalse(events.stream().anyMatch(event -> event instanceof Won || event instanceof Lost || event instanceof Result));
    }

    @Test
    @DisplayName("rejects a move outside the maze")
    void testMoveOutsideMaze() {
        GameSession session = createSession(new Position(0, 0), 3, 0, 3);

        assertThrows(IllegalArgumentException.class, () -> engine().playTurn(session, Direction.LEFT));
        assertEquals(0, session.getTurn());
    }

    @Test
    @DisplayName("rejects a move into a wall")
    void testMoveIntoWall() {
        Position wallPosition = new Position(2, 1);
        GameSession session = createSession(new Position(1, 1), 3, 0, 3);
        when(maze.getCell(wallPosition)).thenReturn(new Wall(wallPosition));

        assertThrows(IllegalArgumentException.class, () -> engine().playTurn(session, Direction.RIGHT));
        assertEquals(0, session.getTurn());
    }

    @Test
    @DisplayName("rejects moves after the game ends")
    void testGameEnds() {
        GameSession session = createSession(new Position(1, 1), 3, 0, 3);
        session.end(GameState.WON);

        assertThrows(IllegalStateException.class, () -> engine().playTurn(session, Direction.RIGHT));
    }

    @Test
    @DisplayName("rejects a null session or direction")
    void testNullSessionAndDirection() {
        assertThrows(NullPointerException.class, () -> engine().playTurn(null, Direction.RIGHT));

        GameSession session = createSession(new Position(1, 1), 3, 0, 3);

        assertThrows(NullPointerException.class, () -> engine().playTurn(session, null));
    }

    @Test
    @DisplayName("wins when the hero reaches the exit")
    void testWin() {
        Position exit = new Position(2, 1);
        GameSession session = createSession(new Position(1, 1), 3, 0, 3);
        when(maze.getCell(exit)).thenReturn(new Exit(exit));

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(GameState.WON, session.getState());
        assertEquals(1, session.getTurn());
        assertTrue(events.stream().anyMatch(event -> event instanceof Won));
        assertTrue(events.stream().anyMatch(event -> event instanceof Result));

        Won won = events.stream().filter(Won.class::isInstance).map(Won.class::cast).findFirst().orElseThrow();
        Result res = events.stream().filter(Result.class::isInstance).map(Result.class::cast).findFirst().orElseThrow();
        assertEquals(session.getElapsed().toMillis(), won.getElapsedTime());
        assertEquals(session.getElapsed().toMillis(), res.getElapsedTime());
        assertTrue(won.getElapsedTime() >= 0);
    }

    @Test
    @DisplayName("loses when a well takes the hero's last life")
    void testLose() {
        Position wellPosition = new Position(2, 1);
        GameSession session = createSession(new Position(1, 1), 1, 1.0, 3);
        when(maze.getCell(wellPosition)).thenReturn(new Well(wellPosition));

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(GameState.LOST, session.getState());
        assertEquals(0, session.getHero().getLives());
        assertTrue(events.stream().anyMatch(event -> event instanceof Lost));
        assertTrue(events.stream().anyMatch(event -> event instanceof Result));

        Lost lost = events.stream().filter(Lost.class::isInstance).map(Lost.class::cast).findFirst().orElseThrow();
        Result res = events.stream().filter(Result.class::isInstance).map(Result.class::cast).findFirst().orElseThrow();
        assertEquals(session.getElapsed().toMillis(), lost.getElapsedTime());
        assertEquals(session.getElapsed().toMillis(), res.getElapsedTime());
        assertTrue(lost.getElapsedTime() >= 0);
    }

    @Test
    @DisplayName("removes a life and returns the hero to the start after entering a well")
    void testReturnsHeroToStart() {
        Position start = new Position(1, 1);
        Position wellPosition = new Position(2, 1);
        GameSession session = createSession(start, 3, 0, 3);
        when(maze.getCell(wellPosition)).thenReturn(new Well(wellPosition));

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(2, session.getHero().getLives());
        assertEquals(start, session.getHeroPos());
        assertTrue(events.stream().anyMatch(event -> event instanceof WellEvent));
    }

    @Test
    @DisplayName("teleports the hero through a loophole")
    void testLoopholeTeleports() {
        Position partner = new Position(4, 4);
        Position loopholePosition = new Position(2, 1);
        GameSession session = createSession(new Position(1, 1), 3, 0, 3);
        when(maze.getCell(loopholePosition)).thenReturn(new Loophole(loopholePosition, partner));

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(partner, session.getHeroPos());
        assertTrue(events.stream().anyMatch(event -> event instanceof LoopholeEvent));
    }

    @Test
    @DisplayName("collects a gem and removes it from the maze")
    void testCollectsGem() {
        Position target = new Position(2, 1);
        GameSession session = createSession(new Position(1, 1), 3, 0, 3);
        session.addGem(new Gem(target));

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(1, session.getHero().getGems());
        assertTrue(session.getGems().isEmpty());
        assertTrue(events.stream().anyMatch(event -> event instanceof GemCollected));
    }

    @Test
    @DisplayName("removes a life when an enemy moves onto the hero")
    void testEnemyContact() {
        Position start = new Position(1, 1);
        Position target = new Position(2, 1);
        Position enemyStart = new Position(4, 1);
        Enemy enemy = new Enemy(enemyStart, enemyStrategy);

        when(enemyStrategy.nextMove(enemyStart, maze, target)).thenReturn(target);
        GameSession session = createSession(start, 3, 0, 3, enemy);

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(2, session.getHero().getLives());
        assertEquals(start, session.getHeroPos());
        assertTrue(events.stream().anyMatch(event -> event instanceof EnemyHit));
    }

    @Test
    @DisplayName("loses when an enemy is already on the hero and removes the last life")
    void testEnemyContactLose() {
        Position start = new Position(1, 1);
        Position target = new Position(2, 1);
        Enemy enemy = new Enemy(target, enemyStrategy);
        GameSession session = createSession(start, 1, 0, 3, enemy);

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(GameState.LOST, session.getState());
        assertEquals(0, session.getHero().getLives());
        assertTrue(events.stream().anyMatch(event -> event instanceof Lost));
    }

    @Test
    @DisplayName("spawns a gem when the random chance succeeds")
    void testSpawnsGem() {
        GameSession session = createSession(new Position(1, 1), 3, 1.0, 3);
        when(random.nextDouble()).thenReturn(0.0);
        when(factory.createGem()).thenAnswer(call -> new Gem(new Position(2, 2)));

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertEquals(1, session.getGems().size());
        assertTrue(events.stream().anyMatch(event -> event instanceof GemSpawned));
    }

    @Test
    @DisplayName("does not spawn a gem when the random chance fails")
    void testGemRandomChance() {
        GameSession session = createSession(new Position(1, 1), 3, 0.5, 3);
        when(random.nextDouble()).thenReturn(0.9);

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertTrue(session.getGems().isEmpty());
        assertFalse(events.stream().anyMatch(event -> event instanceof GemSpawned));
    }

    @Test
    @DisplayName("does not spawn a gem when the maximum is reached")
    void testGemMax() {
        GameSession session = createSession(new Position(1, 1), 3, 1.0, 1);
        session.addGem(new Gem(new Position(3, 3)));

        List<Event> events = engine().playTurn(session, Direction.RIGHT);

        assertFalse(events.stream().anyMatch(event -> event instanceof GemSpawned));
    }
}
