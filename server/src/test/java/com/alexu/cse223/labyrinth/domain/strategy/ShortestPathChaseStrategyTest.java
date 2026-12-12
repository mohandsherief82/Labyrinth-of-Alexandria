package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeReader;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShortestPathChaseStrategyTest {

    @Mock
    private MazeReader mazeReader;

    private ShortestPathChaseStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new ShortestPathChaseStrategy();
    }

    @Test
    @DisplayName("nextMove() returns current position when heroPosition is null")
    void nextMove_returnsCurrentPositionWhenHeroIsNull() {
        Position start = new Position(1, 1);

        Position next = strategy.nextMove(start, mazeReader, null);

        assertEquals(start, next);
        verifyNoInteractions(mazeReader);
    }

    @Test
    @DisplayName("nextMove() returns current position when enemy is already at heroPosition")
    void nextMove_returnsCurrentPositionWhenAlreadyAtHero() {
        Position start = new Position(2, 2);

        Position next = strategy.nextMove(start, mazeReader, start);

        assertEquals(start, next);
    }

    @Test
    @DisplayName("nextMove() returns current position when no walkable path reaches hero")
    void nextMove_returnsCurrentPositionWhenUnreachable() {
        Position start = new Position(0, 0);
        Position hero = new Position(2, 2);

        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);

        Position next = strategy.nextMove(start, mazeReader, hero);

        assertEquals(start, next);
    }

    @Test
    @DisplayName("nextMove() steps around a wall along the shortest walkable A* path")
    void nextMove_takesFirstStepAlongShortestPathAroundObstacle() {
        Position start = new Position(0, 0);
        Position hero = new Position(2, 0);
        Position blockedEast = new Position(1, 0);

        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(true);
        when(mazeReader.allowsEnemy(blockedEast)).thenReturn(false);

        Position next = strategy.nextMove(start, mazeReader, hero);

        // Both north and south are valid first steps along equal-length the shortest paths
        assertTrue(next.equals(new Position(0, 1)) || next.equals(new Position(0, -1)));
        verify(mazeReader, atLeastOnce()).allowsEnemy(blockedEast);
    }
}
