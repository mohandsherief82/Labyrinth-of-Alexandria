package com.alexu.cse223.labyrinth.domain.events;
import com.alexu.cse223.labyrinth.domain.model.Position;

public class Moved extends Event{
    
    private Position movpos;


    
    public Moved(String id,Position pos) {
        super(id);
        this.movpos=pos;
        
    }
    
    public String getType(){
        return "moved to postion " +movpos.toString();
    }
    
    

}
