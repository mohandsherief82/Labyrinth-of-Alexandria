package com.alexu.cse223.labyrinth.domain.events;

public class WellEvent extends Event

{

    public WellEvent(String id) {
        super(id);
    }
    
    @Override 
    public String getType(){
        return "well";
    }

}
