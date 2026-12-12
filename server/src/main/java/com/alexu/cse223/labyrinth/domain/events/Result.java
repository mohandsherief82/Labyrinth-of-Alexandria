package com.alexu.cse223.labyrinth.domain.events;
import java.time.Instant;

import lombok.Getter;


/**
 * Result event emitted when a game session ends (won or lost).
 * Contains the final game statistics including elapsed time.
 */
public class Result extends DomainEvent {
    
    @Getter 
    private int gems;
     @Getter 
     private Instant timestamp ;
      @Getter 
     private int lives;
      @Getter 
     private int turns;
      /** Elapsed game time in milliseconds from session start to end. */
      @Getter 
     private long elapsedTime;
     
     /**
      * Creates a {@link Result} event carrying end-of-game summary statistics.
      *
      * @param gems        total gems collected by the hero
      * @param turns       total turns played
      * @param time        timestamp when the session ended
      * @param lives       remaining hero lives at game end
      * @param elapsedTime elapsed game time in milliseconds from session start to end
      * @param id          the game session id
      */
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

    @Override
    public String summary() {
        return String.format(
                "Game[%s]: gems=%d, lives=%d, turns=%d, elapsed=%dms, endedAt=%s",
                gameId, gems, lives, turns, elapsedTime, timestamp);
    }
}
