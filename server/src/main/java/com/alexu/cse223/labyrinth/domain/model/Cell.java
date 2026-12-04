package com.alexu.cse223.labyrinth.domain.model;
public interface Cell {
    boolean isWalkable();
    boolean allowsEnemy();
    Position getPosition();
    String getType();
    void playerEffect(Hero player);
}


abstract class BaseCell implements Cell {
    private final Position location;

    BaseCell(Position location) { this.location = location; }

    @Override public Position getPosition() { return location; }
    @Override public boolean isWalkable() { return true; }
    @Override public boolean allowsEnemy() { return true; }
    @Override public void playerEffect(Hero player) { }
}


final class Wall extends BaseCell {
    Wall(Position pos) { super(pos); }

    @Override public boolean isWalkable() { return false; }
    @Override public boolean allowsEnemy() { return false; }
    @Override public String getType() { return "WALL"; }
}


final class Floor extends BaseCell {
    Floor(Position pos) { super(pos); }

    @Override public String getType() { return "FLOOR"; }
}

final class Entrance extends BaseCell {
    Entrance(Position pos) { super(pos); }

    @Override public String getType() { return "ENTRANCE"; }
}


final class Exit extends BaseCell {
    Exit(Position pos) { super(pos); }

    @Override public void playerEffect(Hero player) { 
        
        //we will still see where to handle wins
     }
    @Override public String getType() { return "EXIT"; }
}

final class Well extends BaseCell {
    Well(Position pos) { super(pos); }

    @Override public boolean allowsEnemy() { return false; }
    @Override public void playerEffect(Hero player) { player.loseLife(); }
    @Override public String getType() { return "WELL"; }
}


final class Loophole extends BaseCell {
    private final Position partner;

    Loophole(Position pos, Position partner) {
        super(pos);
        this.partner = partner;
    }

    @Override public boolean allowsEnemy() { return false; }
    @Override public void playerEffect(Hero player) { 
        //thinking about it 
        }
    @Override public String getType() { return "LOOPHOLE"; }
}

