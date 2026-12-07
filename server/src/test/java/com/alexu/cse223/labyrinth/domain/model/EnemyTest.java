package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Enemy unit tests")
class EnemyTest {

    @Mock
    private MazeReader mazeReader;

    @Mock
    private EnemyMovementStrategy strategy;

    @Test
    @DisplayName("move() updates enemy position to the position returned by the strategy")
    void move_updatesPositionFromStrategyNextMove() {
        Position startPos = new Position(1, 1);
        Position heroPos = new Position(3, 1);
        Position nextPos = new Position(2, 1);

        Enemy enemy = new Enemy(startPos, strategy);
        when(strategy.nextMove(startPos, mazeReader, heroPos)).thenReturn(nextPos);

        enemy.move(mazeReader, heroPos);

        assertEquals(nextPos, enemy.getPosition());
        verify(strategy).nextMove(startPos, mazeReader, heroPos);
        verifyNoMoreInteractions(strategy);
    }

    @Test
    @DisplayName("move() still delegates to the strategy when hero position is null")
    void move_allowsNullHeroPosition() {
        Position startPos = new Position(0, 0);

        Enemy enemy = new Enemy(startPos, strategy);
        when(strategy.nextMove(startPos, mazeReader, null)).thenReturn(startPos);

        enemy.move(mazeReader, null);

        assertEquals(startPos, enemy.getPosition());
        verify(strategy).nextMove(startPos, mazeReader, null);
    }
}
