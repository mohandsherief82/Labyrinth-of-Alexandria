package com.alexu.cse223.labyrinth.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.repository.InMemoryGameRepository;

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

    GameRepository registry = InMemoryGameRepository.getInstance();

    @AfterEach
    void cleanUp() {
        registry.clear();
    }

    @Test
    @DisplayName("returns the same registry instance")
    void testRegistry() {
        assertSame(registry, InMemoryGameRepository.getInstance());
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
    @DisplayName("registers and finds a maze template")
    void testRegistersAndFindsMazeTemplate() {
        registry.registerMazeTemplate("maze1", 42L, 12, 12);

        var template = registry.getMazeTemplate("maze1");
        assertEquals(42L, template.seed());
        assertEquals(12, template.width());
        assertEquals(12, template.height());
        assertTrue(registry.getMazeIds().contains("maze1"));
    }

    @Test
    @DisplayName("deletes a maze template")
    void testDeletesMazeTemplate() {
        registry.registerMazeTemplate("maze1", 42L, 12, 12);

        assertTrue(registry.deleteMazeTemplate("maze1"));
        assertNull(registry.getMazeTemplate("maze1"));
        assertEquals(0, registry.getMazeIds().size());
    }
}
