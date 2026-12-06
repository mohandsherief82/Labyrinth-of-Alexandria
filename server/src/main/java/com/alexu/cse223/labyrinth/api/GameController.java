package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.*;
import com.alexu.cse223.labyrinth.api.facade.GameFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing the game API under {@code /api}. Delegates all operations to {@link GameFacade} 
 * to keep the presentation layer thin and decoupled from domain logic.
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
        return ResponseEntity.ok(gameFacade.getGame(id));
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
        return ResponseEntity.ok(gameFacade.move(id, request));
    }

    /**
     * Retrieves the latest Heads-Up Display snapshot for a game session.
     *
     * @param id unique identifier of the game session
     * @return HTTP {@code 200 OK} with the projected {@link HudDto}
     */
    @GetMapping("/games/{id}/hud")
    public ResponseEntity<HudDto> getHud(@PathVariable String id) {
        return ResponseEntity.ok(gameFacade.getHud(id));
    }

    /**
     * Resets an existing game session back to its initial state at the maze entrance.
     *
     * @param id unique identifier of the game session to restart
     * @return HTTP {@code 200 OK} with the reset {@link GameStateDto}
     */
    @PostMapping("/games/{id}/restart")
    public ResponseEntity<GameStateDto> restart(@PathVariable String id) {
        return ResponseEntity.ok(gameFacade.restart(id));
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