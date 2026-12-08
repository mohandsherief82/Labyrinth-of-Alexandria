
package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.creation.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.model.cells.Floor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameSessionTest {

    @Mock
    Maze maze;

    @Mock
    RandomSource random;

    @Mock
    LevelContentFactory factory;

    private GameSession createSession() {
        when(maze.getWidth()).thenReturn(2);
        when(maze.getHeight()).thenReturn(2);
        when(maze.getCell(any(Position.class))).thenAnswer(call -> new Floor(call.getArgument(0)));

        return new GameSession("player", maze, Level.EASY, random,
                new HeroImp(3, new Position(0, 0)), 3, 0.5,
                new Enemy[0], 0, factory);
    }

    @Test
    @DisplayName("starts with the correct values")
    void testStartsWithCorrectValues() {
        GameSession session = createSession();

        assertEquals("player", session.getPlayerName());
        assertEquals(Level.EASY, session.getLevel());
        assertEquals(GameState.IN_PROGRESS, session.getState());
        assertEquals(0, session.getTurn());
    }

    @Test
    @DisplayName("adds and removes a gem")
    void testAddsAndRemovesGem() {
        GameSession session = createSession();
        Gem gem = new Gem(new Position(1, 1));

        session.addGem(gem);

        assertEquals(1, session.getGems().size());
        assertTrue(session.removeGem(gem));
        assertTrue(session.getGems().isEmpty());
    }

    @Test
    @DisplayName("advances the turn")
    void testAdvancesTurn() {
        GameSession session = createSession();

        session.advanceTurn();

        assertEquals(1, session.getTurn());
    }

    @Test
    @DisplayName("ends the game")
    void testEndsGame() {
        GameSession session = createSession();

        session.end(GameState.WIN);

        assertEquals(GameState.WIN, session.getState());
        assertNotNull(session.getEndTime());
    }
}
