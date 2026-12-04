package com.alexu.cse223.labyrinth.domain.model;

public interface Hero {
    public boolean isAlive();
    public void gainLife();
    public void loseLife();
    public void move(Cell newpos);
}