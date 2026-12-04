package com.alexu.cse223.labyrinth.api.dto;

/**
 * Stub DTO representing a request to start a new game.
 * To be used once game startup is implemented.
 */
public class StartGameRequestDto {
    private String playerName;
    private String mazeId;
    private String level;
    private Long seed;

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getMazeId() {
        return mazeId;
    }

    public void setMazeId(String mazeId) {
        this.mazeId = mazeId;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Long getSeed() {
        return seed;
    }

    public void setSeed(Long seed) {
        this.seed = seed;
    }
}
