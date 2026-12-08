package com.alexu.cse223.labyrinth.domain.events;

public class EnemyHIt extends Event {
    

    
    public EnemyHIt(String id) {
        super(id);
    }

    @Override 
    public String getType(){
        return "enemy hit";
    }
}
