package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.events.listener.GameEventListener;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The subject side of the Observer pattern. One publisher serves every game, so every
 * listener receives the events of all games and must filter by
 * {@link DomainEvent#getGameId()}. Adding a new kind of listener needs no change to
 * the engine.
 */
public class EventPublisher {

    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Registers a listener for all later events. Subscribing the same listener twice
     * delivers each event to it twice.
     *
     * @param listener the listener; must not be {@code null}
     * @throws NullPointerException if the listener is {@code null}
     */
    public void subscribe(GameEventListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    /**
     * Removes a listener.
     *
     * @param listener the listener to remove
     * @return {@code true} if it was subscribed
     */
    public boolean unsubscribe(GameEventListener listener) {
        return listeners.remove(listener);
    }

    /**
     * Delivers an event to every listener, in the order they subscribed. An exception
     * thrown by a listener is not caught, so it stops the delivery and the turn.
     *
     * @param domainEvent the event to deliver; must not be {@code null}
     * @throws NullPointerException if the event is {@code null}
     */
    public void publish(DomainEvent domainEvent) {
        Objects.requireNonNull(domainEvent);
        for (GameEventListener l : listeners) {
            l.onEvent(domainEvent);
        }
    }
}
