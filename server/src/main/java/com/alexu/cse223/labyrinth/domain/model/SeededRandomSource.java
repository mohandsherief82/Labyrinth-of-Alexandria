package com.alexu.cse223.labyrinth.domain.model;

import java.util.Random;

public class SeededRandomSource implements RandomSource {
    private final Random randomizerSource;

    public SeededRandomSource(long seed) {
        this.randomizerSource = new Random(seed);
    }

    @Override
    public int nextInt(int bound) { return this.randomizerSource.nextInt(bound); }
}
