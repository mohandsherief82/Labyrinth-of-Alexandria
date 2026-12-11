package com.alexu.cse223.labyrinth.domain.events;
import java.time.Instant;

import lombok.Getter;


public class Result extends Event {
    
    @Getter 
    private int gems;
     @Getter 
    private Instant timestamp ;
     @Getter 
    private int lives;
     @Getter 
    private int turns;
    
    public Result(int gems,int turns,Instant time,int lives,String id){
        super(id);
        this.gems=gems;
        this.turns=turns;
        this.timestamp=time;
        this.lives=lives;
        
    }
    
    @Override 
    public String getType(){
        return "result";
    }

}
