package com.alexu.cse223.labyrinth.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers the singleton thread-safety requirement called out explicitly in the
 * project spec ("a favorite Q&A question"). {@link GameRegisteryTest}
 * (note: existing class is named GameRegistryTest) only proves that
 * {@code getInstance()} returns the same reference when called sequentially
 * from a single thread via {@code assertSame}; it never exercises contention.
 * This class forces many threads to race the first call to
 * {@code InMemoryGameRepository.getInstance()} and asserts exactly one
 * instance is ever constructed and handed out.
 *
 * NOTE: because the JVM only has one classloader per test run and the
 * singleton, once initialized, stays initialized for the rest of the suite,
 * this test is only a meaningful proof of thread-safety the FIRST time it
 * runs in a fresh JVM. It is still kept here (rather than discarded) because:
 *   1) it documents the requirement and gives the TA something concrete to
 *      point at in a Q&A session,
 *   2) run in isolation (e.g. `mvn test -Dtest=GameRegistryConcurrencyTest`)
 *      it is a real, cold-start concurrency test,
 *   3) the repeated-identity assertions below still catch a regression where
 *      getInstance() stops being idempotent even post-initialization.
 */
class GameRegistryConcurrencyTest {

    private static final int THREAD_COUNT = 64;

    @Test
    @DisplayName("getInstance() under heavy concurrent contention always yields exactly one instance")
    void testSingletonInstanceIsUniqueUnderConcurrency() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREAD_COUNT);

        List<GameRepository> results = Collections.synchronizedList(
                new java.util.ArrayList<>(THREAD_COUNT));

        for (int i = 0; i < THREAD_COUNT; i++) {
            pool.submit(() -> {
                try {
                    ready.countDown();
                    // All threads block here so they hit getInstance() at
                    // (as close to) the same instant as possible, maximizing
                    // the chance of exposing a race in lazy initialization.
                    start.await();
                    results.add(InMemoryGameRepository.getInstance());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        assertTrue(ready.await(5, TimeUnit.SECONDS), "worker threads failed to start in time");
        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS), "worker threads failed to finish in time");
        pool.shutdownNow();

        assertEquals(THREAD_COUNT, results.size());

        Set<GameRepository> distinctInstances = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        distinctInstances.addAll(results);

        assertEquals(1, distinctInstances.size(),
                "getInstance() returned " + distinctInstances.size()
                        + " distinct instances under concurrent access; expected exactly 1");
    }

    @RepeatedTest(20)
    @DisplayName("repeated sequential calls keep returning the same instance (regression guard)")
    void testRepeatedCallsStayIdempotent() {
        GameRepository first = InMemoryGameRepository.getInstance();
        GameRepository second = InMemoryGameRepository.getInstance();

        assertEquals(System.identityHashCode(first), System.identityHashCode(second));
    }
}
