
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
    @DisplayName("nextMove() delegates to the strategy and returns its next position")
    void testNextMoveDelegatesToStrategy() {
        Position startPos = new Position(1, 1);
        Position heroPos = new Position(3, 1);
        Position nextPos = new Position(2, 1);

        Enemy enemy = new Enemy(startPos, strategy);
        when(strategy.nextMove(startPos, mazeReader, heroPos)).thenReturn(nextPos);

        Position result = enemy.nextMove(mazeReader, heroPos);

        assertEquals(nextPos, result);
        assertEquals(startPos, enemy.getPosition());
        verify(strategy).nextMove(startPos, mazeReader, heroPos);
    }

    @Test
    @DisplayName("move() updates the enemy position")
    void testMoveUpdatesPosition() {
        Position startPos = new Position(1, 1);
        Position nextPos = new Position(2, 1);

        Enemy enemy = new Enemy(startPos, strategy);

        enemy.move(nextPos);

        assertEquals(nextPos, enemy.getPosition());
        verifyNoInteractions(strategy);
    }

    @Test
    @DisplayName("nextMove() still delegates to the strategy when hero position is null")
    void testNextMoveAllowsNullHeroPosition() {
        Position startPos = new Position(0, 0);

        Enemy enemy = new Enemy(startPos, strategy);
        when(strategy.nextMove(startPos, mazeReader, null)).thenReturn(startPos);

        Position result = enemy.nextMove(mazeReader, null);

        assertEquals(startPos, result);
        assertEquals(startPos, enemy.getPosition());
        verify(strategy).nextMove(startPos, mazeReader, null);
    }
}
