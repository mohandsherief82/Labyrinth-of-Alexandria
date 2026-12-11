package com.alexu.cse223.labyrinth.domain.model;

/**
 * Abstraction over a source of pseudorandom numbers.
 *
 * <p>Injecting this abstraction (rather than calling {@link Math#random()} or
 * constructing {@link java.util.Random} directly) makes the game deterministic:
 * a game created with a given seed replays identically, which is required for
 * unit testing per {@code Section 5} of the project specification.</p>
 */
public interface RandomSource {

    /**
     * Returns a pseudorandom, uniformly distributed {@code int} value between
     * {@code 0} (inclusive) and {@code bound} (exclusive).
     *
     * @param bound the upper bound (exclusive); must be positive
     * @return a random integer in the range {@code [0, bound)}
     * @throws IllegalArgumentException if {@code bound} is not positive
     */
    int nextInt(int bound);

    long nextLong();
    
    double nextDouble();
}
