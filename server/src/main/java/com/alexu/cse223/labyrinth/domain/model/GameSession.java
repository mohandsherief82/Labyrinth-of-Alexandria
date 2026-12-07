package com.alexu.cse223.labyrinth.domain.model;

public interface GameSession {
    
    public GameState getState();
    public Level getLevel();
    public int getTurn();
    

}
