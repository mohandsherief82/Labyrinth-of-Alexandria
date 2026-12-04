package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.MazeDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Stub REST controller for maze listing endpoint.
 * To be wired to maze catalog once maze loading is implemented.
 */
@RestController
@RequestMapping("/api/mazes")
public class MazeController {

    @GetMapping
    public ResponseEntity<List<MazeDto>> listMazes() {
        return ResponseEntity.notFound().build();
    }
}
