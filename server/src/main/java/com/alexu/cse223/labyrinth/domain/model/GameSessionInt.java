package com.alexu.cse223.labyrinth.domain.model;

public interface GameSessionInt {
    
    public GameState getState();
    public Level getLevel();
    public int getTurn();
    public Position getHeroPos();
    public void addGem(Gem gem);
    
    

}
