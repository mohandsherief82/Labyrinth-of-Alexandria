package com.alexu.cse223.labyrinth.api.dto;

/**
 * Stub DTO representing the HUD state sent to the Angular client.
 * To be populated once GameFacade and HUD projection are implemented.
 */
public class HudDto {
    private int livesRemaining;
    private Integer heroX;
    private Integer heroY;
    private int turnNumber;
    private double compassBearing;
    private int gemsCollected;
    private String level;

    public int getLivesRemaining() {
        return livesRemaining;
    }

    public void setLivesRemaining(int livesRemaining) {
        this.livesRemaining = livesRemaining;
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

    public int getTurnNumber() {
        return turnNumber;
    }

    public void setTurnNumber(int turnNumber) {
        this.turnNumber = turnNumber;
    }

    public double getCompassBearing() {
        return compassBearing;
    }

    public void setCompassBearing(double compassBearing) {
        this.compassBearing = compassBearing;
    }

    public int getGemsCollected() {
        return gemsCollected;
    }

    public void setGemsCollected(int gemsCollected) {
        this.gemsCollected = gemsCollected;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}
