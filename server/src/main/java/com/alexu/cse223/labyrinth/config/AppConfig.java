package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.ConcreteLevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.HardLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.MediumLevelFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.repository.GameRegistry;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import com.alexu.cse223.labyrinth.facade.HudProjector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration bean definitions for the Labyrinth of Alexandria game.
 *
 * <p>This configuration centralises bean creation so that the {@link GameFacade} can be
 * wired with its dependencies without using {@code @Service} annotations on domain
 * classes. The facade itself is created as a {@link Bean} so that its seed can be
 * injected from application properties.</p>
 *
 * @see GameFacade
 * @see GameRegistry
 * @see GameEngine
 * @see EventPublisher
 * @see MazeGenerator
 * @see HudProjector
 */
@Configuration
public class AppConfig {

    /**
     * Creates the {@link GameFacade} bean. The seed is injected from
     * {@code labyrinth.seed} application property, defaulting to {@code 42L} when
     * not provided. The same seed is used to initialise the random sources for
     * all level content factories, ensuring deterministic behaviour across
     * restarts when a fixed seed is configured.
     *
     * @param seed the RNG seed for deterministic maze and enemy generation
     * @return a new {@link GameFacade} instance
     * @throws NullPointerException if {@code seed} is {@code null}
     */
    @Bean
    public GameFacade gameFacade(@Value("${labyrinth.seed:42}") long seed) {
        return new GameFacade(seed);
    }

    /**
     * Creates the shared {@link EventPublisher} bean used by the engine to
     * publish domain events. Observers such as {@link HudProjector} register
     * with this publisher to receive turn events.
     *
     * @return a new {@link EventPublisher} instance
     */
    @Bean
    public EventPublisher eventPublisher() {
        return new EventPublisher();
    }

    /**
     * Creates the {@link GameEngine} bean wired with the event publisher.
     *
     * @param publisher the event publisher for turn events
     * @return a new {@link GameEngine} instance
     * @throws NullPointerException if {@code publisher} is {@code null}
     */
    @Bean
    public GameEngine gameEngine(EventPublisher publisher) {
        return new GameEngine(publisher);
    }

    /**
     * Creates the {@link MazeGenerator} bean using the configured seed.
     * The generator is deterministic: the same seed always produces the same
     * maze layout.
     *
     * @param seed the RNG seed for maze generation
     * @return a new {@link MazeGenerator} instance
     * @throws NullPointerException if {@code seed} is {@code null}
     */
    @Bean
    public MazeGenerator mazeGenerator(@Value("${labyrinth.seed:42}") long seed) {
        return new MazeGenerator(new SeededRandomSource(seed));
    }

    /**
     * Creates the shared {@link GameRegistry} singleton bean.
     *
     * @return the singleton {@link GameRegistry} instance
     */
    @Bean
    public GameRegistry gameRegistry() {
        return GameRegistry.getInstance();
    }

    /**
     * Creates the shared {@link LevelRegistry} singleton bean and registers the
     * built-in difficulty factories (EASY, MEDIUM, HARD). A fourth level can be
     * added later by registering a new factory without modifying this class.
     *
     * @return the singleton {@link LevelRegistry} instance
     */
    @Bean
    public LevelRegistry levelRegistry() {
        LevelRegistry registry = ConcreteLevelRegistry.getInstance();
        RandomSource randomizer = new SeededRandomSource(42L);
        registry.register(com.alexu.cse223.labyrinth.domain.model.Level.EASY,
                new EasyLevelFactory(randomizer.nextLong()));
        registry.register(com.alexu.cse223.labyrinth.domain.model.Level.MEDIUM,
                new MediumLevelFactory(randomizer.nextLong()));
        registry.register(com.alexu.cse223.labyrinth.domain.model.Level.HARD,
                new HardLevelFactory(randomizer.nextLong()));
        return registry;
    }
}
