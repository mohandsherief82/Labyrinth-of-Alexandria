package com.alexu.cse223.labyrinth.domain.events;

public class Well extends Event

{

    public Well(String id) {
        super(id);
    }
    
    @Override 
    public String getType(){
        return "well";
    }

}
