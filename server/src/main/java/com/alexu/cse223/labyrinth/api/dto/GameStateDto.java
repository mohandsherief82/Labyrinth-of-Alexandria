package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/**
 * Stub DTO representing the state of a game session.
 * To be populated once GameFacade and GameSession are implemented.
 */
public class GameStateDto {
    private String gameId;
    private String state;
    private int turnNumber;
    private String level;
    private Integer heroX;
    private Integer heroY;
    private int livesRemaining;
    private int gemsCollected;
    private List<String> events;

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public void setTurnNumber(int turnNumber) {
        this.turnNumber = turnNumber;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Integer getHeroX() {
        return heroX;
    }

    public void setHeroX(Integer heroX) {
        this.heroX = heroX;
    }

    public Integer getHeroY() {
        return heroY;
    }

    public void setHeroY(Integer heroY) {
        this.heroY = heroY;
    }

    public int getLivesRemaining() {
        return livesRemaining;
    }

    public void setLivesRemaining(int livesRemaining) {
        this.livesRemaining = livesRemaining;
    }

    public int getGemsCollected() {
        return gemsCollected;
    }

    public void setGemsCollected(int gemsCollected) {
        this.gemsCollected = gemsCollected;
    }

    public List<String> getEvents() {
        return events;
    }

    public void setEvents(List<String> events) {
        this.events = events;
    }
}
