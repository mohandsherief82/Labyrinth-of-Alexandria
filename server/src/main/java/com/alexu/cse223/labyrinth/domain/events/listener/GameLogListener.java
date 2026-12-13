package com.alexu.cse223.labyrinth.domain.events.listener;

import com.alexu.cse223.labyrinth.domain.events.DomainEvent;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Listener that logs domain events for debugging and auditing.
 */
public class GameLogListener implements GameEventListener {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    @Override
    public void onEvent(DomainEvent domainEvent) {
        String timestamp = LocalTime.now().format(TIME_FORMAT);
        String formatted = String.format("[%s] [%-6s] [%-14s] %s",
                timestamp,
                domainEvent.getGameId(),
                domainEvent.getType(),
                domainEvent.summary());

        System.out.println(formatted);
    }
}
