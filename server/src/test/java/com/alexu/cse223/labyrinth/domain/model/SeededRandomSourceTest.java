package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class SeededRandomSourceTest {
    @Test
    @DisplayName("seed is unchanged after multiple times of use")
    void testSeedUnchanged() {
        long seed = 12L;

        SeededRandomSource seededSource1 = new SeededRandomSource(seed);

        for (int i = 0; i < 50; i++) {
            seededSource1.nextInt(10);
        }

        assertEquals(seed, seededSource1.getSeed());
    }

    @Test
    @DisplayName("two sources with same seed are always independent but identical on same number of calls")
    void testSameSeed() {
        long seed = 243L;

        SeededRandomSource seededSource1 = new SeededRandomSource(seed);
        SeededRandomSource seededSource2 = new SeededRandomSource(seed);

        int bound = 100;

        for (int i = 0; i < 50; i++) {
            assertEquals(seededSource1.nextInt(bound), seededSource2.nextInt(bound));
            assertEquals(seededSource1.nextLong(), seededSource2.nextLong());
        }

        seededSource1.nextInt(bound);

        assertNotEquals(seededSource1.nextInt(bound), seededSource2.nextInt(bound));



    }

    @Test
    @DisplayName("no exceptions thrown during normal operation")
    void testNoExceptions() {
        SeededRandomSource r = new SeededRandomSource(1L);
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 100000; i++) {
                r.nextInt(1000);
                r.nextLong();
            }
        });
    }
}
