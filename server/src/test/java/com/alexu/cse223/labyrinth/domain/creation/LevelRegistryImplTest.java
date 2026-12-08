
package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class LevelRegistryImplTest {

    @Test
    @DisplayName("registers and finds a factory")
    void testFindFactory() {
        LevelRegistryImpl registry = LevelRegistryImpl.getInstance();
        EasyLevelFactory factory = new EasyLevelFactory(1);

        registry.register(Level.EASY, factory);

        assertSame(factory, registry.getFactory(Level.EASY));
    }

    @Test
    @DisplayName("returns null for an unregistered level")
    void testUnregisteredLevel() {
        assertNull(LevelRegistryImpl.getInstance().getFactory(Level.MEDIUM));
    }
}
