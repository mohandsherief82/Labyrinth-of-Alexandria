package com.alexu.cse223.labyrinth.domain.events;

public class Won extends Event

{

    public Won(String id) {
        super(id);
    }
    
    public String getType(){
        return "won";
    }

}
