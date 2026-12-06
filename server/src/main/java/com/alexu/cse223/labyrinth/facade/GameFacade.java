package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.api.dto.*;
import com.alexu.cse223.labyrinth.domain.model.Level;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Application facade serving as the single entry point from the REST layer into the game domain.
 * Coordinates session lifecycle, turn execution, and HUD/DTO projection so controllers never
 * interact directly with the engine, maze, or event bus.
 */
@Service
public class GameFacade {

    // ==================== MOCK GAME DATA ====================
    // Hardcoded in-memory game state until GameEngine, GameRegistry, and HudProjector are made.
    
    private Map<String, GameStateDto> mockGames = new HashMap<>();

    private String[][] SAMPLE_GRID = {
            {"WALL", "WALL",     "WALL",  "WALL",     "WALL",  "WALL",  "WALL",  "WALL"},
            {"WALL", "ENTRANCE", "FLOOR", "FLOOR",    "FLOOR", "FLOOR", "FLOOR", "WALL"},
            {"WALL", "FLOOR",    "WALL",  "FLOOR",    "WELL",  "FLOOR", "FLOOR", "WALL"},
            {"WALL", "FLOOR",    "FLOOR", "FLOOR",    "WALL",  "FLOOR", "FLOOR", "WALL"},
            {"WALL", "FLOOR",    "WALL",  "LOOPHOLE", "FLOOR", "FLOOR", "FLOOR", "WALL"},
            {"WALL", "FLOOR",    "FLOOR", "FLOOR",    "FLOOR", "FLOOR", "FLOOR", "WALL"},
            {"WALL", "FLOOR",    "FLOOR", "LOOPHOLE", "FLOOR", "FLOOR", "EXIT",  "WALL"},
            {"WALL", "WALL",     "WALL",  "WALL",     "WALL",  "WALL",  "WALL",  "WALL"}
    };

    private List<PositionDto> ENEMIES = List.of(
            new PositionDto(5, 5),
            new PositionDto(2, 6)
    );

    private List<PositionDto> GEMS = List.of(
            new PositionDto(3, 2)
    );

    private GameStateDto buildState(String id, Level level, PositionDto hero, List<String> events) {
        
        HudDto hud = new HudDto(3, hero, 1, 45.0, 0, level);

        return new GameStateDto(
                id,
                "IN_PROGRESS",
                level,
                8,
                8,
                SAMPLE_GRID,
                hero,
                ENEMIES,
                GEMS,
                hud,
                events
        );
    }

    // ==================== END MOCK GAME DATA ====================


    /**
     * Returns summary metadata for all mazes currently registered in the catalogue.
     *
     * @return list of available {@link MazeSummaryDto} entries; never {@code null}
     */
    public List<MazeSummaryDto> listMazes() {
        return List.of(new MazeSummaryDto("maze-1", "Kom El-Shoqafa", 8, 8));
    }

    /**
     * Initializes and registers a new game session using the requested maze and difficulty level.
     *
     * @param req start-game parameters including maze ID, difficulty level, and optional seed
     * @return the newly created {@link GameStateDto} positioned at the maze entrance
     */
    public GameStateDto startGame(StartGameRequestDto req) {
        String id = UUID.randomUUID().toString();
        GameStateDto initial = buildState(id, req.level(), new PositionDto(1, 1), List.of());
        mockGames.put(id, initial);
        return initial;
    }

    /**
     * Fetches the current state snapshot of a registered game session.
     *
     * @param id unique id of the game session
     * @return the {@link GameStateDto} for {@code id}
     */
    public GameStateDto getGame(String id) {
        return mockGames.get(id);
    }

    /**
     * Applies one hero movement step in the specified direction and returns the resulting game state.
     *
     * @param id  unique id of the active game session
     * @param req movement payload containing the cardinal direction ({@code UP}, {@code DOWN}, {@code LEFT}, {@code RIGHT})
     * @return updated {@link GameStateDto} reflecting the hero's new position and emitted turn events
     */
    public GameStateDto move(String id, MoveRequestDto req) {
        GameStateDto current = mockGames.get(id);
        PositionDto pos = current.heroPosition();

        PositionDto next = switch (req.direction()) {
            case "UP"    -> new PositionDto(pos.x(), pos.y() - 1);
            case "DOWN"  -> new PositionDto(pos.x(), pos.y() + 1);
            case "LEFT"  -> new PositionDto(pos.x() - 1, pos.y());
            case "RIGHT" -> new PositionDto(pos.x() + 1, pos.y());
            default      -> pos;
        };

        GameStateDto updated = buildState(id, current.level(), next, List.of("HeroMoved"));
        mockGames.put(id, updated);
        return updated;
    }

    /**
     * Retrieves the latest HUD projection for the specified game session.
     *
     * @param id unique id of the game session
     * @return the session's current {@link HudDto}
     */
    public HudDto getHud(String id) {
        return mockGames.get(id).hud();
    }

    /**
     * Resets an existing game session back to the entrance with initial lives and empty turn events.
     *
     * @param id unique id of the game session to restart
     * @return the reset {@link GameStateDto}
     */
    public GameStateDto restart(String id) {
        GameStateDto current = mockGames.get(id);
        GameStateDto reset = buildState(id, current.level(), new PositionDto(1, 1), List.of());
        mockGames.put(id, reset);
        return reset;
    }

    /**
     * Removes a game session from active storage.
     *
     * @param id unique id of the game session to delete
     */
    public void delete(String id) {
        mockGames.remove(id);
    }
}
