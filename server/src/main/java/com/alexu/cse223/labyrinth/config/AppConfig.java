package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.creation.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.ConcreteLevelRegistry;
import com.alexu.cse223.labyrinth.domain.creation.MazeGenerator;
import com.alexu.cse223.labyrinth.domain.creation.factories.EasyLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.HardLevelFactory;
import com.alexu.cse223.labyrinth.domain.creation.factories.MediumLevelFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.events.listener.GameLogListener;
import com.alexu.cse223.labyrinth.domain.events.listener.HudProjector;
import com.alexu.cse223.labyrinth.domain.model.Level;
import com.alexu.cse223.labyrinth.adapter.JsonMazeAdapter;
import com.alexu.cse223.labyrinth.adapter.MazeFileGenerator;
import com.alexu.cse223.labyrinth.adapter.TextMazeAdapter;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.repository.GameRepository;
import com.alexu.cse223.labyrinth.repository.InMemoryGameRepository;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Spring configuration bean definitions for the Labyrinth of Alexandria game.
 *
 * <p>This configuration centralises bean creation and performs true dependency
 * injection: every dependency of {@link GameFacade} is created as a Spring bean
 * and injected through the facade's constructor. The facade no longer creates
 * its own {@link GameEngine}, {@link EventPublisher}, or {@link MazeGenerator}
 * instances.</p>
 */
@Configuration
public class AppConfig {

    /**
     * Creates the shared {@link GameRepository} singleton bean.
     *
     * @return the singleton {@link GameRepository} instance
     */
    @Bean
    public GameRepository gameRegistry() {
        GameRepository registry = InMemoryGameRepository.getInstance();

        TextMazeAdapter textAdapter = new TextMazeAdapter();
        JsonMazeAdapter jsonAdapter = new JsonMazeAdapter();

        Path directory = MazeFileGenerator.getMazeDirectory();

        try {
            Files.createDirectories(directory);

            try (Stream<Path> files = Files.list(directory)) {
                for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                    String fileName = file.getFileName().toString();
                    String id = fileName.substring(0, fileName.lastIndexOf('.'));

                    Maze maze;

                    if (fileName.endsWith(".txt")) {
                        maze = textAdapter.load(file);
                    } else if (fileName.endsWith(".json")) {
                        maze = jsonAdapter.load(file);
                    } else {
                        continue;
                    }

                    registry.registerLoadedMaze(id, maze);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not load maze files", e);
        }

        if (registry.getMazeIds().isEmpty()) {
            throw new IllegalStateException("No maze files found in the mazes folder");
        }

        return registry;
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
        registry.register(Level.EASY, new EasyLevelFactory(randomizer.nextLong()));
        registry.register(Level.MEDIUM, new MediumLevelFactory(randomizer.nextLong()));
        registry.register(Level.HARD, new HardLevelFactory(randomizer.nextLong()));
        return registry;
    }

    /**
     * Creates the shared {@link EventPublisher} bean used by the engine to
     * publish domain events. Observers such as {@link HudProjector}
     * register with this publisher to receive turn events.
     *
     * @return a new {@link EventPublisher} instance
     */
    @Bean
    public EventPublisher eventPublisher() {
        EventPublisher publisher = new EventPublisher();
        publisher.subscribe(new GameLogListener());

        return publisher;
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
        List<EventPublisher> publishers = new ArrayList<>();
        if (publisher != null) {
            publishers.add(publisher);
        }

        return new GameEngine(publishers);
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
     * Creates the {@link GameFacade} bean with all its dependencies injected
     * through the constructor. The seed is injected from
     * {@code labyrinth.seed} application property, defaulting to {@code 42L}
     * when not provided.
     *
     * @param registry      the game session and maze template registry
     * @param levelRegistry the difficulty level to factory registry
     * @param eventPublisher the domain event publisher
     * @param engine        the game turn engine
     * @param mazeGenerator the procedural maze generator
     * @param seed          the RNG seed for deterministic maze and enemy generation
     * @return a new {@link GameFacade} instance
     * @throws NullPointerException if any dependency is {@code null}
     */
    @Bean
    public GameFacade gameFacade(GameRepository registry,
                                 LevelRegistry levelRegistry,
                                 EventPublisher eventPublisher,
                                 GameEngine engine,
                                 MazeGenerator mazeGenerator,
                                 @Value("${labyrinth.seed:42}") long seed) {
        return new GameFacade(registry, levelRegistry, eventPublisher, engine, mazeGenerator, seed);
    }
}
