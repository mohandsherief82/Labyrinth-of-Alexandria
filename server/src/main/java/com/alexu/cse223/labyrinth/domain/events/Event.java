package com.alexu.cse223.labyrinth.domain.events;

public abstract class Event {
    String GameId;
   
    
    public Event(String id){
        this.GameId=id;
    }
    
    public String getGameId(){
        return GameId;
    }
    abstract String getType();

}
