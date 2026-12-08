package com.alexu.cse223.labyrinth.domain.events;

public class Lost extends Event{

    public Lost(String id) {
        super(id);
    }
    
    
    @Override 
    public String getType(){
        return "lost";
    }

}
