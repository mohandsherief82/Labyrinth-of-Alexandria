package com.alexu.cse223.labyrinth.domain.model;

public interface Hero {
    public boolean isAlive();
    public void gainLife();
    //also returns the player to the   entracne
    public void loseLife();
    public void move(Cell newpos);
    public void teleport(Position pos);
  
    
}