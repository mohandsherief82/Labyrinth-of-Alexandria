package com.alexu.cse223.labyrinth.domain.events;

public class GemCollected extends Event {

    public GemCollected(String id) {
        super(id);
    }
    
    @Override 
    public String getType(){
        return "gem collected";
    }

}
