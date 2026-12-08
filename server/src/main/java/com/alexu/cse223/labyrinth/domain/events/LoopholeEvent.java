package com.alexu.cse223.labyrinth.domain.events;

public class LoopholeEvent extends Event{

    public LoopholeEvent(String id) {
        super(id);
    }
    
    @Override 
    public String getType(){
        return "loophole";
    }
    
    

}
