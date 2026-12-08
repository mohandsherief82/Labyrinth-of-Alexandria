package com.alexu.cse223.labyrinth.domain.events;

public class Loophole extends Event{

    public Loophole(String id) {
        super(id);
    }
    
    @Override 
    public String getType(){
        return "loophole";
    }
    
    

}
