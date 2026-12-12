package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeReader;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RandomWalkStrategyTest {

    @Mock
    private MazeReader mazeReader;

    @Mock
    private RandomSource randomSource;

    @Test
    @DisplayName("nextMove() returns current position when heroPosition is null")
    void nextMove_returnsCurrentPositionWhenHeroIsNull() {
        Position start = new Position(2, 2);
        RandomWalkStrategy strategy = new RandomWalkStrategy(randomSource);

        Position next = strategy.nextMove(start, mazeReader, null);

        assertEquals(start, next);
        verify(mazeReader, times(4)).allowsEnemy(any(Position.class));
        verifyNoInteractions(randomSource);
    }

    @Test
    @DisplayName("nextMove() returns current position when no neighboring cell is walkable")
    void nextMove_returnsCurrentPositionWhenTrapped() {
        Position start = new Position(2, 2);
        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);

        RandomWalkStrategy strategy = new RandomWalkStrategy(randomSource);
        Position next = strategy.nextMove(start, mazeReader, null);

        assertEquals(start, next);
        verify(mazeReader, times(4)).allowsEnemy(any(Position.class));
        verifyNoInteractions(randomSource);
    }

    @Test
    @DisplayName("nextMove() picks the legal neighbor chosen by RandomSource")
    void nextMove_selectsCandidateAtRandomIndex() {
        Position start = new Position(1, 1);
        Position firstWalkable = new Position(2, 1);
        Position secondWalkable = new Position(0, 1);

        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);
        when(mazeReader.allowsEnemy(firstWalkable)).thenReturn(true);
        when(mazeReader.allowsEnemy(secondWalkable)).thenReturn(true);
        when(randomSource.nextInt(2)).thenReturn(0);

        RandomWalkStrategy strategy = new RandomWalkStrategy(randomSource);
        Position next = strategy.nextMove(start, mazeReader, null);

        assertEquals(secondWalkable, next);
        verify(randomSource).nextInt(2);
    }

    @Test
    @DisplayName("Constructing with the same seed produces repeatable move sequences")
    void seededConstructor_reproducesMoveSequence() {
        Position start = new Position(5, 5);

        RandomWalkStrategy firstRun = new RandomWalkStrategy(new SeededRandomSource(12345L));
        RandomWalkStrategy secondRun = new RandomWalkStrategy(new SeededRandomSource(12345L));

        for (int step = 0; step < 10; step++) {
            assertEquals(
                    firstRun.nextMove(start, mazeReader, null),
                    secondRun.nextMove(start, mazeReader, null)
            );
        }
    }
}
