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
      @Getter 
     private long elapsedTime;
     
     public Result(int gems,int turns,Instant time,int lives,long elapsedTime,String id){
         super(id);
         this.gems=gems;
         this.turns=turns;
         this.timestamp=time;
         this.lives=lives;
         this.elapsedTime=elapsedTime;
         
     }
     
     @Override 
     public String getType(){
         return "result";
     }

}