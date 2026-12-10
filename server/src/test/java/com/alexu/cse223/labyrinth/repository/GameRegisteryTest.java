package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.GameSession;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameRegistryTest {

    @Mock
    GameSession session;

    @Mock
    Maze maze;

    GameRegistry registry = GameRegistry.getInstance();

    @AfterEach
    void cleanUp() {
        registry.clear();
    }

    @Test
    @DisplayName("returns the same registry instance")
    void testRegistry() {
        assertSame(registry, GameRegistry.getInstance());
    }

    @Test
    @DisplayName("registers and finds a session")
    void testRegistersAndFindsSession() {
        when(session.getId()).thenReturn("game1");

        registry.registerSession(session);

        assertSame(session, registry.getSession("game1"));
        assertEquals(1, registry.sessionCount());
    }

    @Test
    @DisplayName("removes a registered session")
    void testRemovesSession() {
        when(session.getId()).thenReturn("game1");
        registry.registerSession(session);

        registry.removeSession("game1");

        assertNull(registry.getSession("game1"));
        assertEquals(0, registry.sessionCount());
    }

    @Test
    @DisplayName("registers and finds a maze")
    void testRegistersAndFindsMaze() {
        registry.registerMazeTemplate("maze1", maze);

        assertSame(maze, registry.getMaze("maze1"));
        assertTrue(registry.getMazeIds().contains("maze1"));
    }
}
