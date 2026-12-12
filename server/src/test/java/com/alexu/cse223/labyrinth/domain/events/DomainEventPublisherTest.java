
package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.events.listener.GameEventListener;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DomainEventPublisherTest {

    @Test
    @DisplayName("sends every event to the listener")
    void testSendEveryEvent() {
        EventPublisher publisher = new EventPublisher();
        List<DomainEvent> received = new ArrayList<>();

        publisher.subscribe(event -> received.add(event));

        List<DomainEvent> domainEvents = List.of(
                new Moved("game", new Position(1, 1)),
                new WellDomainEvent("game"),
                new TeleportedThroughLoophole("game"),
                new EnemyHit("game"),
                new GemCollected("game"),
                new GemSpawned("game", new Position(2, 2)),
                new Won("game", 1000L),
                new Lost("game", 1000L),
                new Result(2, 5, Instant.now(), 3, 1000L, "game")
        );

        for (DomainEvent domainEvent : domainEvents) {
            publisher.publish(domainEvent);
        }

        assertEquals(domainEvents, received);
    }

    @Test
    @DisplayName("sends events to every subscribed listener")
    void testSendsEventSubscribers() {
        EventPublisher publisher = new EventPublisher();
        List<DomainEvent> first = new ArrayList<>();
        List<DomainEvent> second = new ArrayList<>();
        DomainEvent domainEvent = new Moved("game", new Position(1, 1));

        publisher.subscribe(received -> first.add(received));
        publisher.subscribe(received -> second.add(received));
        publisher.publish(domainEvent);

        assertEquals(List.of(domainEvent), first);
        assertEquals(List.of(domainEvent), second);
    }

    @Test
    @DisplayName("stops sending events after unsubscribing")
    void testUnsubscribe() {
        EventPublisher publisher = new EventPublisher();
        List<DomainEvent> received = new ArrayList<>();
        GameEventListener listener = event -> received.add(event);

        publisher.subscribe(listener);
        assertTrue(publisher.unsubscribe(listener));

        publisher.publish(new Won("game", 1000L));

        assertTrue(received.isEmpty());
        assertFalse(publisher.unsubscribe(listener));
    }

    @Test
    @DisplayName("allows duplicate subscriptions")
    void testAllowsDuplicateSubscriptions() {
        EventPublisher publisher = new EventPublisher();
        List<DomainEvent> received = new ArrayList<>();
        GameEventListener listener = event -> received.add(event);
        DomainEvent domainEvent = new Won("game", 1000L);

        publisher.subscribe(listener);
        publisher.subscribe(listener);
        publisher.publish(domainEvent);

        assertEquals(2, received.size());
    }

    @Test
    @DisplayName("rejects a null listener")
    void testNullListener() {
        assertThrows(NullPointerException.class, () -> new EventPublisher().subscribe(null));
    }

    @Test
    @DisplayName("rejects a null event")
    void testNullEvent() {
        assertThrows(NullPointerException.class, () -> new EventPublisher().publish(null));
    }
}
