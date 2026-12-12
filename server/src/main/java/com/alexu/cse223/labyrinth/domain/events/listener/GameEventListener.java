package com.alexu.cse223.labyrinth.domain.events.listener;

import com.alexu.cse223.labyrinth.domain.events.DomainEvent;

/**
 * An observer of one game. The engine publishes events and does not know what the
 * listeners do with them: the HUD projector, an event log or an achievement tracker.
 */
public interface GameEventListener {

    /**
     * Called once for every event of the game this listener is subscribed to, in the
     * order the events happened. It runs on the thread that plays the turn, so it
     * should be quick and should not call back into the engine.
     *
     * @param domainEvent the event; never {@code null}
     */
    void onEvent(DomainEvent domainEvent);
}
