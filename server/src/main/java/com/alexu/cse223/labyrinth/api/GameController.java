package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.ErrorDto;
import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.MoveRequestDto;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * Stub REST controller for game lifecycle endpoints.
 * All methods are placeholders returning not-implemented responses.
 * To be wired to GameFacade once the domain layer is complete.
 */
@RestController
@RequestMapping("/api/games")
public class GameController {

    @PostMapping
    public ResponseEntity<GameStateDto> startGame(@RequestBody StartGameRequestDto request) {
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameStateDto> getGame(@PathVariable String id) {
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/moves")
    public ResponseEntity<GameStateDto> makeMove(@PathVariable String id,
                                                 @RequestBody MoveRequestDto move) {
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/hud")
    public ResponseEntity<HudDto> getHud(@PathVariable String id) {
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/restart")
    public ResponseEntity<GameStateDto> restartGame(@PathVariable String id) {
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable String id) {
        return ResponseEntity.notFound().build();
    }
}
