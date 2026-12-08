package com.alexu.cse223.labyrinth.domain.engine;
 
import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.cells.Cell;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
 
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
 
/**
 * Plays turns. The engine holds no game state of its own: everything lives in the
 * {@link GameSession} it is given, so one engine can serve every game. It enforces
 * the rules of section 2 of the handout and reports what happened as
 * {@link Event}s, which it also publishes to the listeners of its publisher.
 *
 * <p>One turn is: the hero moves, the new cell's effect applies, every enemy moves,
 * collisions are re-checked and a gem may spawn. The game ends the moment the hero
 * reaches an exit or runs out of lives, and the rest of that turn is skipped.</p>
 */
public class GameEngine {
 
    private static final String EXIT = "EXIT";
    private static final String FLOOR = "FLOOR";
    private static final String LOOPHOLE = "LOOPHOLE";
    private static final String WELL = "WELL";
 
    private final EventPublisher publisher;
 
    /**
     * Creates an engine that announces every event to the given publisher. The
     * publisher is shared by all games, so a listener that cares about one game must
     * compare each event's game id with its own game's id.
     *
     * @param publisher where events are delivered; must not be {@code null}
     * @throws NullPointerException if the publisher is {@code null}
     */
    public GameEngine(EventPublisher publisher) {
        this.publisher = Objects.requireNonNull(publisher);
    }
 
    /**
     * Plays one turn. A rejected move changes nothing and does not consume a turn.
     * The caller must not play two turns of the same session at once.
     *
     * @param session the game to advance; must not be {@code null}
     * @param dir     the direction the hero steps in; must not be {@code null}
     * @return the events of this turn in the order they happened, never empty for an
     *         accepted move
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalStateException    if the game has already ended
     * @throws IllegalArgumentException if the target cell is off the grid or not walkable
     */
    public List<Event> playTurn(GameSession session, Direction dir) {
        Objects.requireNonNull(session);
        Objects.requireNonNull(dir);
        if (session.getState() != GameState.IN_PROGRESS) {
            throw new IllegalStateException("The game has already ended");
        }
 
        Hero hero = session.getHero();
        Maze maze = session.getMaze();
        Position from = hero.getPosition();
        Position target = from.neighbor(dir);
        if (!inBounds(maze, target) || !maze.getCell(target).isWalkable()) {
            throw new IllegalArgumentException("Cannot move " + dir + " from " + from);
        }
 
        List<Event> events = new ArrayList<>();
 
        // 1. the hero steps and the new cell's effect applies
        Cell cell = maze.getCell(target);
        
        hero.move(cell);
        if (WELL.equals(cell.getType())) {
            emit(session, events, new WellEvent(session.getId()));
        } else if (LOOPHOLE.equals(cell.getType())) {
            emit(session, events,new LoopholeEvent(session.getId()));
        }
        
        emit(session, events, new Moved(session.getId(),hero.getPosition()));
        collectGem(session, events);
        if (endIfOver(session, events, cell, target)) {
            return events;
        }
 
        // 2. the hero may have walked into an enemy
        resolveContact(session, events);
        if (endIfOver(session, events, null, null)) {
            return events;
        }
 
        // 3. enemies move, then collisions are checked again
        moveEnemies(session);
        resolveContact(session, events);
        if (endIfOver(session, events, null, null)) {
            return events;
        }
 
        // 4. the world may spawn a gem
        spawnGemIfDue(session, events);
        session.advanceTurn();
        return events;
    }
 
    /** Picks up every gem on the hero's cell. */
    private void collectGem(GameSession session, List<Event> events) {
        Hero hero = session.getHero();
        for (Gem gem : session.getGems()) {
            if (gem.getPosition().equals(hero.getPosition())) {
                session.removeGem(gem);
                hero.gainLife();
                emit(session, events, new GemCollected(session.getId()));
            }
        }
    }
 
    /** Costs one life if any enemy shares the hero's cell, however many there are. */
    private void resolveContact(GameSession session, List<Event> events) {
        Hero hero = session.getHero();
        Position at = hero.getPosition();
        for (Enemy e : session.getEnemies()) {
            if (e.getPosition().equals(at)) {
                hero.loseLife();
                emit(session, events,new EnemyHIt(session.getId()));
                
                return;
            }
        }
    }
 
    /**
     * Ends the game if the hero is out of lives, or stands on the exit it just stepped
     * onto. Counts the turn when it does.
     *
     * @return {@code true} if the game ended and the turn must stop here
     */
    private boolean endIfOver(GameSession session, List<Event> events, Cell steppedOn, Position target) {
        Hero hero = session.getHero();
        if (!hero.isAlive()) {
            finish(session, events, GameState.LOSS);
            return true;
        }
        if (steppedOn != null && EXIT.equals(steppedOn.getType())
                && hero.getPosition().equals(target)) {
            finish(session, events, GameState.WIN);
            return true;
        }
        return false;
    }
 
    /**
     * Counts the final turn, ends the session, then announces the outcome followed by
     * a {@link Result} event carrying the score: gems collected, turns taken, lives
     * remaining and the time the game ended. Elapsed time is the session's start time
     * up to that end time.
     */
    private void finish(GameSession session, List<Event> events, GameState result) {
        session.advanceTurn();
        session.end(result);
        Event event;
        if(result==GameState.WIN)  event= new Won(session.getId());
        else event= new Lost(session.getId());
        emit(session, events, event);
 
        Hero hero = session.getHero();
        emit(session, events, new Result(hero.getGems(), session.getTurn(),session.getEndTime(), hero.getLives(), session.getId()));
    }
 
    /**
     * Moves each enemy one cell as its strategy decides. The engine itself refuses a
     * target that is off the grid, forbidden to enemies or held by another enemy, so a
     * faulty strategy cannot break the rules. A refused enemy stays where it is.
     */
    private void moveEnemies(GameSession session) {
        Maze maze = session.getMaze();
        Position heroAt = session.getHero().getPosition();
        for (Enemy e : session.getEnemies()) {
            e.move(maze, heroAt);
 
        }
    }
 
    /**
     * With probability {@code gemRate}, and while fewer than {@code maxGems} lie on the
     * board, puts a gem on a random free floor cell. The random source is always
     * consulted in the same order, so a seeded game replays identically.
     */
    private void spawnGemIfDue(GameSession session, List<Event> events) {
        if (session.getGems().size() >= session.getMaxGems()) {
            return;
        }
        if (session.getRandom().nextDouble() >= session.getGemRate()) {
            return;
        }
        Maze maze = session.getMaze();
        List<Position> free = new ArrayList<>();
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Position p = new Position(x, y);
                if (FLOOR.equals(maze.getCell(p).getType()) && isFree(session, p)) {
                    free.add(p);
                }
            }
        }
        if (free.isEmpty()) {
            return;
        }
        Position chosen = free.get(session.getRandom().nextInt(free.size()));
        session.addGem(session.getLevelFactory().createGem(chosen));
        emit(session, events, new GemSpawned(session.getId(), chosen));
    }
 
    /** A cell is free when neither the hero, an enemy nor a gem is on it. */
    private boolean isFree(GameSession session, Position p) {
        if (p.equals(session.getHero().getPosition()) || enemyAt(session, p)) {
            return false;
        }
        for (Gem g : session.getGems()) {
            if (g.getPosition().equals(p)) {
                return false;
            }
        }
        return true;
    }
 
    private boolean enemyAt(GameSession session, Position p) {
        for (Enemy e : session.getEnemies()) {
            if (e.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }
 
    private boolean inBounds(Maze maze, Position p) {
        return p.getX() >= 0 && p.getY() >= 0
                && p.getX() < maze.getWidth() && p.getY() < maze.getHeight();
    }
 
    /** Records an event in the turn's list and delivers it to the listeners. */
    private void emit(GameSession session, List<Event> events, Event event) {
        events.add(event);
        publisher.publish(event);
    }
}