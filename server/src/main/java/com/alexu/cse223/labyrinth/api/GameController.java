package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.*;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * REST controller exposing the game API under {@code /api}. Delegates all operations to {@link GameFacade}
 * to keep the presentation layer thin and decoupled from domain logic.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>{@code GET /api/mazes} - list maze templates</li>
 *   <li>{@code POST /api/mazes/templates} - save a maze template</li>
 *   <li>{@code DELETE /api/mazes/templates/{id}} - delete a maze template</li>
 *   <li>{@code POST /api/games} - start a new game</li>
 *   <li>{@code GET /api/games/{id}} - get game state</li>
 *   <li>{@code POST /api/games/{id}/moves} - play one turn</li>
 *   <li>{@code GET /api/games/{id}/hud} - get HUD data</li>
 *   <li>{@code POST /api/games/{id}/restart} - restart a game</li>
 *   <li>{@code POST /api/games/{id}/save} - save a game session</li>
 *   <li>{@code GET /api/games/{id}/saved} - list saved sessions</li>
 *   <li>{@code DELETE /api/games/{id}} - delete a game session</li>
 * </ul>
 */
@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api")
public class GameController {

    private final GameFacade gameFacade;

    /**
     * Constructs the controller with the required {@link GameFacade} entry point.
     *
     * @param gameFacade the application facade coordinating game sessions and turns.
     */
    public GameController(GameFacade gameFacade) {
        this.gameFacade = gameFacade;
    }

    /**
     * Lists all mazes available in the catalogue so the client can present a selection menu.
     *
     * @return HTTP {@code 200 OK} with the list of {@link MazeSummaryDto} entries (empty if none are registered)
     */
    @GetMapping("/mazes")
    public ResponseEntity<List<MazeSummaryDto>> listMazes() {
        return ResponseEntity.ok(gameFacade.listMazes());
    }

    /**
     * Saves a maze template in the catalogue. The template is only stored after a maze
     * has been successfully generated from the seed, ensuring that invalid seeds are
     * never persisted.
     *
     * @param request payload containing maze id, seed, width, and height
     * @return HTTP {@code 200 OK} when the template was saved successfully
     */
    @PostMapping("/mazes/templates")
    public ResponseEntity<Void> saveMazeTemplate(@RequestBody MazeTemplateRequest request) {
        gameFacade.saveMazeTemplate(request.id(), request.seed(), request.width(), request.height());
        return ResponseEntity.ok().build();
    }

    /**
     * Deletes a maze template from the catalogue.
     *
     * @param id the maze template id
     * @return HTTP {@code 200 OK} with {@code true} if a template was removed, {@code false} if none existed
     */
    @DeleteMapping("/mazes/templates/{id}")
    public ResponseEntity<Boolean> deleteMazeTemplate(@PathVariable String id) {
        boolean deleted = gameFacade.deleteMazeTemplate(id);
        return ResponseEntity.ok(deleted);
    }

    /**
     * Creates and initializes a new game session for the requested maze and difficulty level.
     *
     * @param request payload containing player name, maze identifier, difficulty level, and optional RNG seed
     * @return HTTP {@code 201 Created} with the initial {@link GameStateDto}
     */
    @PostMapping("/games")
    public ResponseEntity<GameStateDto> startGame(@RequestBody StartGameRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gameFacade.startGame(request));
    }

    /**
     * Retrieves the current snapshot of an existing game session.
     *
     * @param id unique id of the game session
     * @return HTTP {@code 200 OK} with the session's {@link GameStateDto}
     */
    @GetMapping("/games/{id}")
    public ResponseEntity<GameStateDto> getGame(@PathVariable String id) {
        GameStateDto session = gameFacade.getGame(id);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(session);
    }

    /**
     * Executes one player turn by moving the hero in the requested cardinal direction.
     *
     * @param id      unique identifier of the active game session
     * @param request payload specifying the hero's movement direction
     * @return HTTP {@code 200 OK} with the updated {@link GameStateDto} and turn events
     */
    @PostMapping("/games/{id}/moves")
    public ResponseEntity<GameStateDto> move(@PathVariable String id, @RequestBody MoveRequestDto request) {
        GameStateDto updated = gameFacade.move(id, request);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    /**
     * Retrieves the latest Heads-Up Display snapshot for a game session.
     *
     * @param id unique identifier of the game session
     * @return HTTP {@code 200 OK} with the projected {@link HudDto}
     */
    @GetMapping("/games/{id}/hud")
    public ResponseEntity<HudDto> getHud(@PathVariable String id) {
        HudDto hud = gameFacade.getHud(id);
        if (hud == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(hud);
    }

    /**
     * Resets an existing game session back to its initial state at the maze entrance.
     *
     * @param id unique identifier of the game session to restart
     * @return HTTP {@code 200 OK} with the reset {@link GameStateDto}
     */
    @PostMapping("/games/{id}/restart")
    public ResponseEntity<GameStateDto> restart(@PathVariable String id) {
        GameStateDto restarted = gameFacade.restart(id);
        if (restarted == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(restarted);
    }

    /**
     * Saves the entire game session state, including hero position, enemies on the board,
     * and the last played time.
     *
     * @param id      unique identifier of the game session to save
     * @param request save request containing the save name
     * @return HTTP {@code 200 OK} with {@code true} if saved, {@code false} if session not found
     */
    @PostMapping("/games/{id}/save")
    public ResponseEntity<Boolean> saveSession(@PathVariable String id,
                                               @RequestBody SaveGameRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        boolean saved = gameFacade.saveSession(id, request.saveName());
        return ResponseEntity.ok(saved);
    }

    /**
     * Returns all saved game sessions along with their last saved time.
     *
     * @return HTTP {@code 200 OK} with a map of save name to saved session info
     */
    @GetMapping("/games/saved")
    public ResponseEntity<Map<String, GameFacade.SavedSessionInfo>> getSavedSessions() {
        Map<String, GameFacade.SavedSessionInfo> saved = gameFacade.getSavedSessions();
        return ResponseEntity.ok(saved);
    }

    /**
     * Deletes an existing game session from active storage.
     *
     * @param id unique identifier of the game session to delete
     * @return HTTP {@code 204 No Content} once the session is removed
     */
    @DeleteMapping("/games/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        gameFacade.delete(id);
        return ResponseEntity.noContent().build();
    }
}
