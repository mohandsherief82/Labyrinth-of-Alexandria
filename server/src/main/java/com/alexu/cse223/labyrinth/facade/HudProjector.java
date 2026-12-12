package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.events.EnemyHit;
import com.alexu.cse223.labyrinth.domain.events.Event;
import com.alexu.cse223.labyrinth.domain.events.GameEventListener;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.GemSpawned;
import com.alexu.cse223.labyrinth.domain.events.Lost;
import com.alexu.cse223.labyrinth.domain.events.Moved;
import com.alexu.cse223.labyrinth.domain.events.WellEvent;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.domain.events.Won;

import java.util.Objects;

import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.domain.model.Position;
import lombok.Setter;

/**
 * Observer that accumulates domain events and projects them to a {@link HudDto}.
 * One {@code HudProjector} is created per game session and updated as events
 * are emitted by the engine during each turn.
 *
 * <p>Implements the Observer pattern: the {@link com.alexu.cse223.labyrinth.domain.engine.GameEngine} publishes events
 * through {@link com.alexu.cse223.labyrinth.domain.events.EventPublisher}, and this
 * projector registers as a listener to stay in sync without the engine needing
 * to know anything about the HUD.</p>
 */
public class HudProjector implements GameEventListener {

    private final String gameId;
    private final Level level;

    public HudProjector(String gameId, Level level) {
        this.gameId = Objects.requireNonNull(gameId);
        this.level = Objects.requireNonNull(level);
    }
    /**
     * -- SETTER --
     *  Sets the hero's lives (used on game start or restart).
     *
     * @param lives starting lives
     */
    @Setter
    
    private int lives = 3;
    private int x = 1;
    private int y = 1;
    private int turnNumber = 0;
    /**
     * -- SETTER --
     *  Sets the compass bearing toward the nearest exit.
     *
     * @param bearing bearing in degrees
     */
    @Setter
    private double compassBearing = 0.0;
    private int gemsCollected = 0;

    @Override
    public void onEvent(Event event) {
        if (!gameId.equals(event.getGameId())) {
            return;
        }
        
        if (event instanceof Moved) {
            turnNumber++;
        } else if (event instanceof WellEvent) {
            lives = Math.max(lives - 1, 0);
        } else if (event instanceof EnemyHit) {
            lives = Math.max(lives - 1, 0);
        }else if (event instanceof GemCollected) {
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
     * Projects the accumulated state to a {@link HudDto}.
     *
     * @return the current HUD snapshot
     */
    public HudDto toDto() {
        return new HudDto(lives, new PositionDto(x, y), turnNumber, compassBearing, gemsCollected, level);
    }

    /**
     * Resets the HUD to its initial state.
     */
    public void reset(Position entrance) {
        lives = 3;
        x = entrance.getX();
        y = entrance.getY();
        turnNumber = 0;
        gemsCollected = 0;
        compassBearing = 0.0;   // handled at game facade
    }
}
