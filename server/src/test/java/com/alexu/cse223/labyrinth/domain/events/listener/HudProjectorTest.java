package com.alexu.cse223.labyrinth.domain.events.listener;

import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link HudProjector}. Uses plain JUnit assertions (no Mockito needed)
 * because {@link HudProjector} is a simple state accumulator.
 */
class HudProjectorTest {

    @Test
    @DisplayName("initial state has default values")
    void testInitialState() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        HudDto hud = projector.toDto();

        assertEquals(3, hud.lives());
        assertEquals(new PositionDto(1, 1), hud.position());
        assertEquals(0, hud.turnNumber());
        assertEquals(0.0, hud.compassBearing());
        assertEquals(0, hud.gemsCollected());
        assertEquals(Level.EASY, hud.level());
    }

    @Test
    @DisplayName("Moved event increments turn number")
    void testMovedIncrementsTurn() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.onEvent(new Moved("game-1", new Position(1, 1)));

        assertEquals(1, projector.toDto().turnNumber());
    }

    @Test
    @DisplayName("multiple Moved events increment turn number")
    void testMultipleMovesIncrementTurn() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.onEvent(new Moved("game-1", new Position(1, 1)));
        projector.onEvent(new Moved("game-1", new Position(2, 1)));
        projector.onEvent(new Moved("game-1", new Position(3, 1)));

        assertEquals(3, projector.toDto().turnNumber());
    }

    @Test
    @DisplayName("WellEvent decrements lives")
    void testWellEventDecrementsLives() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.onEvent(new WellDomainEvent("game-1"));

        assertEquals(2, projector.toDto().lives());
    }

    @Test
    @DisplayName("EnemyHit decrements lives and resets position to entrance")
    void testEnemyHitDecrementsLivesWithoutChangingPosition() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.setPosition(4, 5);

        projector.onEvent(new EnemyHit("game-1"));

        assertEquals(2, projector.toDto().lives());
        assertEquals(new PositionDto(4, 5), projector.toDto().position());
    }

    @Test
    @DisplayName("GemCollected increments gems and increases lives up to cap")
    void testGemCollected() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.onEvent(new GemCollected("game-1"));

        assertEquals(1, projector.toDto().gemsCollected());
        assertEquals(4, projector.toDto().lives()); // 3 + 1 = 4
    }

    @Test
    @DisplayName("GemCollected caps lives at 5")
    void testGemCollectedCapsAtFive() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        // Set lives to 5 first via multiple gem collections
        for (int i = 0; i < 3; i++) {
            projector.onEvent(new GemCollected("game-1"));
        }
        assertEquals(5, projector.toDto().lives()); // capped at 5

        projector.onEvent(new GemCollected("game-1"));
        assertEquals(5, projector.toDto().lives()); // still capped at 5
        assertEquals(4, projector.toDto().gemsCollected()); // gems still count
    }

    @Test
    @DisplayName("setPosition updates position")
    void testSetPosition() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.setPosition(5, 3);

        assertEquals(new PositionDto(5, 3), projector.toDto().position());
    }

    @Test
    @DisplayName("setLives updates lives")
    void testSetLives() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.setLives(1);

        assertEquals(1, projector.toDto().lives());
    }

    @Test
    @DisplayName("setCompassBearing updates bearing")
    void testSetCompassBearing() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.setCompassBearing(45.0);

        assertEquals(45.0, projector.toDto().compassBearing());
    }

    @Test
    @DisplayName("Won and Lost events do not change lives or position")
    void testWonAndLostNoChange() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.onEvent(new Won("game-1", 1000L));
        projector.onEvent(new Lost("game-1", 1000L));

        assertEquals(3, projector.toDto().lives());
        assertEquals(new PositionDto(1, 1), projector.toDto().position());
    }

    @Test
    @DisplayName("GemSpawned does not change gemsCollected")
    void testGemSpawnedNoChange() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);
        projector.onEvent(new GemSpawned("game-1", new Position(3, 3)));

        assertEquals(0, projector.toDto().gemsCollected());
    }

    @Test
    @DisplayName("ignores events from another game")
    void testIgnoresEventsFromAnotherGame() {
        HudProjector projector = new HudProjector("game-1", Level.EASY);

        projector.onEvent(new Moved("game-2", new Position(4, 4)));
        projector.onEvent(new WellDomainEvent("game-2"));
        projector.onEvent(new GemCollected("game-2"));

        assertEquals(3, projector.toDto().lives());
        assertEquals(0, projector.toDto().turnNumber());
        assertEquals(0, projector.toDto().gemsCollected());
    }
}
