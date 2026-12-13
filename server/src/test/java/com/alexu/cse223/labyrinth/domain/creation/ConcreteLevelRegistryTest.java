
package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.model.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

class ConcreteLevelRegistryTest {

    @Test
    @DisplayName("registers and finds a factory")
    void testFindFactory() {
        ConcreteLevelRegistry registry = ConcreteLevelRegistry.getInstance();
        EasyLevelFactory factory = new EasyLevelFactory(1);

        registry.register(Level.EASY, factory);

        assertSame(factory, registry.getFactory(Level.EASY));
    }

    @Test
    @DisplayName("does not accept a null level")
    void testNullLevel() {
        ConcreteLevelRegistry registry = ConcreteLevelRegistry.getInstance();

        assertThrows(NullPointerException.class, () -> registry.getFactory(null));
    }
}
