package com.alexu.cse223.labyrinth.domain.model;

/**
 * One square of the labyrinth grid. A cell knows where it is, who may enter it
 * and what happens to the hero who arrives on it.
 *
 * <p>The cell types are wall, floor, entrance, exit, well and loophole.
 * Code outside this package works with them only through this interface.</p>
 */
public interface Cell {

    /**
     * Tells whether the hero may move onto this cell. A walkable cell is not
     * necessarily safe: a well is walkable but costs a life.
     *
     * @return {@code true} if the hero may enter, {@code false} if a move here
     *         must be rejected
     */
    boolean isWalkable();

    /**
     * Tells whether an enemy may move onto this cell.
     *
     * @return {@code true} if enemies may enter; {@code false} for walls, wells
     *         and loopholes
     */
    boolean allowsEnemy();

    /**
     * Gives the location of this cell in the maze.
     *
     * @return the position of this cell
     */
    Position getPosition();

    /**
     * Gives the name of this cell's type, for describing the maze to clients.
     *
     * @return one of {@code "WALL"}, {@code "FLOOR"}, {@code "ENTRANCE"},
     *         {@code "EXIT"}, {@code "WELL"} or {@code "LOOPHOLE"}
     */
    String getType();

    /**
     * Applies this cell's effect to a hero who has just moved onto it. The
     * caller must first check {@link #isWalkable()} and move the hero here.
     * Many cells have no effect.
     *
     * @param player the hero who arrived; must not be {@code null}
     */
    void playerEffect(Hero player);
}


/**
 * Shared behaviour of all cells: stores the position and, by default, lets both
 * the hero and enemies enter and has no effect on the hero.
 */
abstract class BaseCell implements Cell {
    private final Position location;

    /**
     * Creates a cell at the given location.
     *
     * @param location the position of the cell in the maze
     */
    BaseCell(Position location) { this.location = location; }

    @Override public Position getPosition() { return location; }

    @Override public boolean isWalkable() { return true; }

    @Override public boolean allowsEnemy() { return true; }

    @Override public void playerEffect(Hero player) { }
}


/** A solid cell that neither the hero nor enemies can enter. */
final class Wall extends BaseCell {
    /**
     * Creates a wall.
     *
     * @param pos the position of the wall
     */
    Wall(Position pos) { super(pos); }

    @Override public boolean isWalkable() { return false; }

    @Override public boolean allowsEnemy() { return false; }

    @Override public String getType() { return "WALL"; }

}


/** An open cell with no effect of its own. */
final class Floor extends BaseCell {

    /**
     * Creates a floor cell.
     *
     * @param pos the position of the floor cell
     */
    Floor(Position pos) { super(pos); }

    @Override public String getType() { return "FLOOR"; }
}

/** The cell where the hero starts and returns to after losing a life. */
final class Entrance extends BaseCell {

    /**
     * Creates the entrance.
     *
     * @param pos the position of the entrance
     */
    Entrance(Position pos) { super(pos); }

    @Override public String getType() { return "ENTRANCE"; }
}


/**
 * A way out of the labyrinth. Reaching it should win the game; this class does
 * not handle the win yet.
 */
final class Exit extends BaseCell {

    /**
     * Creates an exit.
     *
     * @param pos the position of the exit
     */
    Exit(Position pos) { super(pos); }

    @Override public void playerEffect(Hero player) {

        //we will still see where to handle wins
     }

    @Override public String getType() { return "EXIT"; }
}

/**
 * An unlit shaft. The hero who steps in loses a life and returns to the
 * entrance. Enemies never enter it.
 */
final class Well extends BaseCell {
    /**
     * Creates a well.
     *
     * @param pos the position of the well
     */
    Well(Position pos) { super(pos); }

    @Override public boolean allowsEnemy() { return false; }


    @Override public void playerEffect(Hero player) {
        player.loseLife();
     }

    @Override public String getType() { return "WELL"; }
}


/**
 * A collapsed passage that teleports the hero to its partner without costing a
 * life. Enemies never enter it.
 */
final class Loophole extends BaseCell {
    private final Position partner;

    /**
     * Creates one end of a loophole pair.
     *
     * @param pos     the position of this loophole
     * @param partner the position the hero is sent to
     */
    Loophole(Position pos, Position partner) {
        super(pos);
        this.partner = partner;
    }

    @Override public boolean allowsEnemy() { return false; }
    @Override public void playerEffect(Hero player) {
        player.teleport(partner);

        }
    @Override public String getType() { return "LOOPHOLE"; }
}