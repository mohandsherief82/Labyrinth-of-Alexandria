package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.events.EnemyHit;
import com.alexu.cse223.labyrinth.domain.events.Event;
import com.alexu.cse223.labyrinth.domain.events.GameEventListener;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.GemSpawned;
import com.alexu.cse223.labyrinth.domain.events.Lost;
import com.alexu.cse223.labyrinth.domain.events.Moved;
import com.alexu.cse223.labyrinth.domain.events.WellEvent;
import com.alexu.cse223.labyrinth.domain.events.Won;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;

/**
 * Observer that accumulates domain events and projects them to a {@link HudDto}.
 * One {@code HudProjector} is created per game session and updated as events
 * are emitted by the engine during each turn.
 *
 * <p>Implements the Observer pattern: the {@link GameEngine} publishes events
 * through {@link com.alexu.cse223.labyrinth.domain.events.EventPublisher}, and this
 * projector registers as a listener to stay in sync without the engine needing
 * to know anything about the HUD.</p>
 */
public class HudProjector implements GameEventListener {

    private int lives = 3;
    private int x = 1;
    private int y = 1;
    private int turnNumber = 0;
    private double compassBearing = 0.0;
    private int gemsCollected = 0;

    @Override
    public void onEvent(Event event) {
        if (event instanceof Moved moved) {
            turnNumber++;
        } else if (event instanceof WellEvent) {
            lives = Math.max(lives - 1, 0);
        } else if (event instanceof EnemyHit) {
            lives = Math.max(lives - 1, 0);
            x = 1;
            y = 1;
        } else if (event instanceof GemCollected) {
            gemsCollected++;
            lives = Math.min(lives + 1, 5);
        } else if (event instanceof GemSpawned) {
            // No HUD change; gem appears on board but not yet collected
        } else if (event instanceof Won || event instanceof Lost) {
            // Game over — no further HUD updates needed
        }
    }

    /**
     * Updates the hero's position from a move event.
     *
     * @param x new x coordinate
     * @param y new y coordinate
     */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Sets the hero's lives (used on game start or restart).
     *
     * @param lives starting lives
     */
    public void setLives(int lives) {
        this.lives = lives;
    }

    /**
     * Sets the compass bearing toward the nearest exit.
     *
     * @param bearing bearing in degrees
     */
    public void setCompassBearing(double bearing) {
        this.compassBearing = bearing;
    }

    /**
     * Projects the accumulated state to a {@link HudDto}.
     *
     * @return the current HUD snapshot
     */
    public HudDto toDto() {
        return new HudDto(lives, new PositionDto(x, y), turnNumber, compassBearing, gemsCollected, null);
    }
}
