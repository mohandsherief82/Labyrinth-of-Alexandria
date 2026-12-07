package com.alexu.cse223.labyrinth.domain.model;

import java.util.Random;

/**
 * A {@link RandomSource} backed by a seeded {@link java.util.Random}.
 *
 * <p>Because the underlying generator is constructed from a fixed seed, two
 * instances created with the same seed produce identical sequences of numbers.
 * This is what makes the game deterministic: given the same seed and the same
 * sequence of player moves, the game will always play out the same way.</p>
 */
public class SeededRandomSource implements RandomSource {
    private final Random delegate;
    private final long seed;

    /**
     * Constructs a seeded random source using the given seed.
     *
     * @param seed the initial seed for the underlying {@link Random}; the same
     *             seed always produces the same sequence of random numbers
     */
    public SeededRandomSource(long seed) {
        this.delegate = new Random(seed);
        this.seed = seed;
    }

    /**
     * Returns the seed of the random source for testing.
     * @return the seed used for the pseudorandom generator.
     */
    long getSeed() {return this.seed;}

    /**
     * Returns a pseudorandom, uniformly distributed {@code int} value between
     * {@code 0} (inclusive) and {@code bound} (exclusive).
     *
     * @param bound the upper bound (exclusive); must be positive
     * @return a random integer in the range {@code [0, bound)}
     */
    @Override
    public int nextInt(int bound) {
        return this.delegate.nextInt(bound);
    }

    @Override
    public long nextLong() { return this.delegate.nextLong(); }
    
    @Override 
    public double nextDouble(){return this.delegate.nextDouble(); }
}
