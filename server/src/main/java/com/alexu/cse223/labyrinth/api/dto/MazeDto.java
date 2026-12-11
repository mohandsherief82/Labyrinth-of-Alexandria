package com.alexu.cse223.labyrinth.api.dto;

/**
 * Stub DTO representing a maze available for selection.
 * To be populated once Maze loading is implemented.
 */
public class MazeDto {
    private String mazeId;
    private int width;
    private int height;

    public String getMazeId() {
        return mazeId;
    }

    public void setMazeId(String mazeId) {
        this.mazeId = mazeId;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }
}
