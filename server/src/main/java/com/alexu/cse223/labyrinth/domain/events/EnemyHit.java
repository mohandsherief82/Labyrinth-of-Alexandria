package com.alexu.cse223.labyrinth.domain.events;

public class EnemyHit extends Event {
    

    
    public EnemyHit(String id) {
        super(id);
    }

    @Override 
    public String getType(){
        return "enemy hit";
    }
}
