package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeReader;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EnemyMovementStrategyTest {

    @Mock
    private MazeReader mazeReader;

    static Stream<EnemyMovementStrategy> allStrategies() {
        return Stream.of(
                new RandomWalkStrategy(42L),
                new GreedyChaseStrategy(3, 42L),
                new ShortestPathChaseStrategy()
        );
    }

    @Test
    @DisplayName("CARDINAL_DIRECTIONS defines the four expected (dx, dy) offsets")
    void cardinalDirections_hasExpectedOffsets() {
        assertEquals(4, EnemyMovementStrategy.CARDINAL_DIRECTIONS.length);
        assertArrayEquals(new int[]{-1, 0}, EnemyMovementStrategy.CARDINAL_DIRECTIONS[0]); // west
        assertArrayEquals(new int[]{1, 0}, EnemyMovementStrategy.CARDINAL_DIRECTIONS[1]);  // east
        assertArrayEquals(new int[]{0, 1}, EnemyMovementStrategy.CARDINAL_DIRECTIONS[2]);  // north
        assertArrayEquals(new int[]{0, -1}, EnemyMovementStrategy.CARDINAL_DIRECTIONS[3]); // south
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("allStrategies")
    @DisplayName("All strategies return current position when heroPosition is null")
    void allStrategies_returnCurrentPositionWhenHeroIsNull(EnemyMovementStrategy strategy) {
        Position start = new Position(2, 2);

        Position next = strategy.nextMove(start, mazeReader, null);

        assertEquals(start, next);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("allStrategies")
    @DisplayName("All strategies return current position when no neighboring cell is walkable")
    void allStrategies_returnCurrentPositionWhenCompletelyBlocked(EnemyMovementStrategy strategy) {
        Position start = new Position(2, 2);
        Position hero = new Position(4, 4);
        when(mazeReader.allowsEnemy(any(Position.class))).thenReturn(false);

        Position next = strategy.nextMove(start, mazeReader, hero);

        assertEquals(start, next);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("allStrategies")
    @DisplayName("All strategies choose the sole walkable neighbor when only one exists")
    void allStrategies_pickOnlyWalkableNeighbor(EnemyMovementStrategy strategy) {
        Position start = new Position(2, 2);
        Position hero = new Position(4, 2);
        Position onlyWalkable = new Position(3, 2); // east neighbor: (2 + 1, 2 + 0)

        when(mazeReader.allowsEnemy(onlyWalkable)).thenReturn(true);
        when(mazeReader.allowsEnemy(hero)).thenReturn(true);

        Position next = strategy.nextMove(start, mazeReader, hero);

        assertEquals(onlyWalkable, next);
    }
}
