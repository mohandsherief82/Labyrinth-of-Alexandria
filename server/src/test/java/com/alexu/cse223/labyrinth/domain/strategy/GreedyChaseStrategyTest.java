package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeReader;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GreedyChaseStrategy unit tests")
class GreedyChaseStrategyTest {

    @Mock
    private MazeReader mazeReader;

    @Test
    @DisplayName("nextMove() returns current position when heroPosition is null")
    void nextMove_returnsCurrentPositionWhenHeroIsNull() {
        Position start = new Position(2, 2);
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(3, 42L);

        Position next = strategy.nextMove(start, mazeReader, null);

        assertEquals(start, next);
        verifyNoInteractions(mazeReader);
    }

    @Test
    @DisplayName("nextMove() falls back to deterministic random walk when hero is outside senseRadius")
    void nextMove_fallsBackToRandomWalkWhenOutsideRadius() {
        Position start = new Position(0, 0);
        Position hero = new Position(4, 0);
        Position eastNeighbor = new Position(1, 0);

        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);
        when(mazeReader.allowsEnemy(eastNeighbor)).thenReturn(true);

        GreedyChaseStrategy firstRun = new GreedyChaseStrategy(2, 99L);
        GreedyChaseStrategy secondRun = new GreedyChaseStrategy(2, 99L);

        assertEquals(eastNeighbor, firstRun.nextMove(start, mazeReader, hero));
        assertEquals(eastNeighbor, secondRun.nextMove(start, mazeReader, hero));
    }

    @Test
    @DisplayName("nextMove() chooses the walkable neighbor with smallest Manhattan distance to hero")
    void nextMove_picksNeighborClosestToHeroByManhattanDistance() {
        Position start = new Position(1, 1);
        Position hero = new Position(3, 2);

        Position closerEast = new Position(2, 1);
        Position closerSouth = new Position(1, 0);

        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);
        when(mazeReader.allowsEnemy(closerEast)).thenReturn(true);
        when(mazeReader.allowsEnemy(closerSouth)).thenReturn(true);

        GreedyChaseStrategy strategy = new GreedyChaseStrategy(5, 42L);
        Position next = strategy.nextMove(start, mazeReader, hero);

        assertEquals(closerEast, next);
    }

    @Test
    @DisplayName("nextMove() chooses the walkable neighbor with smallest Manhattan distance to hero with tie-breaking")
        void nextMove_picksNeighborClosestToHeroWithTiebreaking() {
        Position start = new Position(1, 1);
        Position hero = new Position(3, 2);

        Position closerEast = new Position(2, 1);
        Position closerNorth = new Position(1, 2);

        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);
        when(mazeReader.allowsEnemy(closerEast)).thenReturn(true);
        when(mazeReader.allowsEnemy(closerNorth)).thenReturn(true);

        GreedyChaseStrategy strategy = new GreedyChaseStrategy(5, 42L);
        Position next = strategy.nextMove(start, mazeReader, hero);

        // Should choose east, since it would have found east first
        // and the south wouldn't do any better if chosen.
        assertEquals(closerEast, next);
    }

    @Test
    @DisplayName("nextMove() stays in current position when inside senseRadius but all neighbors are blocked")
    void nextMove_staysPutWhenAllNeighborsBlockedInsideRadius() {
        Position start = new Position(2, 2);
        Position hero = new Position(3, 2);

        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);

        GreedyChaseStrategy strategy = new GreedyChaseStrategy(4, 42L);
        Position next = strategy.nextMove(start, mazeReader, hero);

        assertEquals(start, next);
    }
}
