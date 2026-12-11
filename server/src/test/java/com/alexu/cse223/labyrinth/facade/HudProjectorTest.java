package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.Position;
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
        HudProjector projector = new HudProjector();
        HudDto hud = projector.toDto();

        assertEquals(3, hud.lives());
        assertEquals(new PositionDto(1, 1), hud.position());
        assertEquals(0, hud.turnNumber());
        assertEquals(0.0, hud.compassBearing());
        assertEquals(0, hud.gemsCollected());
    }

    @Test
    @DisplayName("Moved event increments turn number")
    void testMovedIncrementsTurn() {
        HudProjector projector = new HudProjector();
        projector.onEvent(new Moved("game-1", new Position(1, 1)));

        assertEquals(1, projector.toDto().turnNumber());
    }

    @Test
    @DisplayName("multiple Moved events increment turn number")
    void testMultipleMovesIncrementTurn() {
        HudProjector projector = new HudProjector();
        projector.onEvent(new Moved("game-1", new Position(1, 1)));
        projector.onEvent(new Moved("game-1", new Position(2, 1)));
        projector.onEvent(new Moved("game-1", new Position(3, 1)));

        assertEquals(3, projector.toDto().turnNumber());
    }

    @Test
    @DisplayName("WellEvent decrements lives")
    void testWellEventDecrementsLives() {
        HudProjector projector = new HudProjector();
        projector.onEvent(new WellEvent("game-1"));

        assertEquals(2, projector.toDto().lives());
    }

    @Test
    @DisplayName("EnemyHit decrements lives and resets position to entrance")
    void testEnemyHitDecrementsLivesAndResetsPosition() {
        HudProjector projector = new HudProjector();
        projector.onEvent(new EnemyHit("game-1"));

        assertEquals(2, projector.toDto().lives());
        assertEquals(new PositionDto(1, 1), projector.toDto().position());
    }

    @Test
    @DisplayName("GemCollected increments gems and increases lives up to cap")
    void testGemCollected() {
        HudProjector projector = new HudProjector();
        projector.onEvent(new GemCollected("game-1"));

        assertEquals(1, projector.toDto().gemsCollected());
        assertEquals(4, projector.toDto().lives()); // 3 + 1 = 4
    }

    @Test
    @DisplayName("GemCollected caps lives at 5")
    void testGemCollectedCapsAtFive() {
        HudProjector projector = new HudProjector();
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
        HudProjector projector = new HudProjector();
        projector.setPosition(5, 3);

        assertEquals(new PositionDto(5, 3), projector.toDto().position());
    }

    @Test
    @DisplayName("setLives updates lives")
    void testSetLives() {
        HudProjector projector = new HudProjector();
        projector.setLives(1);

        assertEquals(1, projector.toDto().lives());
    }

    @Test
    @DisplayName("setCompassBearing updates bearing")
    void testSetCompassBearing() {
        HudProjector projector = new HudProjector();
        projector.setCompassBearing(45.0);

        assertEquals(45.0, projector.toDto().compassBearing());
    }

    @Test
    @DisplayName("Won and Lost events do not change lives or position")
    void testWonAndLostNoChange() {
        HudProjector projector = new HudProjector();
        projector.onEvent(new Won("game-1", 1000L));
        projector.onEvent(new Lost("game-1", 1000L));

        assertEquals(3, projector.toDto().lives());
        assertEquals(new PositionDto(1, 1), projector.toDto().position());
    }

    @Test
    @DisplayName("GemSpawned does not change gemsCollected")
    void testGemSpawnedNoChange() {
        HudProjector projector = new HudProjector();
        projector.onEvent(new GemSpawned("game-1", new Position(3, 3)));

        assertEquals(0, projector.toDto().gemsCollected());
    }
}
