package com.alexu.cse223.labyrinth.domain.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.events.EnemyHit;
import com.alexu.cse223.labyrinth.domain.events.DomainEvent;
import com.alexu.cse223.labyrinth.domain.events.EventPublisher;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.GemSpawned;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.events.Lost;
import com.alexu.cse223.labyrinth.domain.events.Moved;
import com.alexu.cse223.labyrinth.domain.events.Result;
import com.alexu.cse223.labyrinth.domain.events.WellDomainEvent;
import com.alexu.cse223.labyrinth.domain.events.Won;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.cells.Cell;

/**
 * Plays turns. The engine holds no game state of its own: everything lives in the
 * {@link GameSession} it is given, so one engine can serve every game. It enforces
 * the rules of section 2 of the handout and reports what happened as
 * {@link DomainEvent}s, which it also publishes to the listeners of its publisher.
 *
 * <p>One turn is: the hero moves, the new cell's effect applies, every enemy moves,
 * collisions are re-checked and a gem may spawn. The game ends the moment the hero
 * reaches an exit or runs out of lives, and the rest of that turn is skipped.</p>
 */
public class GameEngine {
 
    private final EventPublisher publisher;
 
    /**
     * Creates an engine that announces every event to the given publisher. The
     * publisher is shared by all games, so a listener that cares about one game must
     * compare each event's game id with its own game's id.
     *
     * @throws NullPointerException if the publisher is {@code null}
     * @param publisher the domain event publisher
     */
    public GameEngine(EventPublisher publisher) {
        if (publisher == null) {
            throw new NullPointerException("Missing publishers");
        }

        this.publisher = publisher;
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
    public List<DomainEvent> playTurn(GameSession session, Direction dir) {
        Objects.requireNonNull(session);
        Objects.requireNonNull(dir);

        if (session.getState() != GameState.IN_PROGRESS) {
            throw new IllegalStateException("The game has already ended");
        }
 
        Hero hero = session.getHero();
        Maze maze = session.getMaze();

        Position from = hero.getPosition();
        Position target = from.neighbor(dir);

        Cell cell = maze.getCell(target);

        if (!maze.isInside(target) || !cell.isWalkable()) {
            throw new IllegalArgumentException("Cannot move " + dir + " from " + from);
        }

        List<DomainEvent> domainEvents = new ArrayList<>();
        
        hero.move(cell);

        switch (cell.getType()) {
            case WELL -> emit(domainEvents, new WellDomainEvent(session.getId()));
            case LOOPHOLE -> emit(domainEvents, new TeleportedThroughLoophole(session.getId()));
            default -> {}
        }

        emit(domainEvents, new Moved(session.getId(), hero.getPosition()));
        Gem collected = collectGem(hero, session.getGems(), session.getId(), domainEvents);
        if (collected != null) {
            session.removeGem(collected);
        }

        if (this.endIfOver(session, domainEvents, cell, target)) {
            return domainEvents;
        }
 
        // The hero may have walked into an enemy. If hit, enemies return to
        // their original positions and do not move again during this turn.
        boolean enemyHit = resolveContact(session, domainEvents);

        if (endIfOver(session, domainEvents, null, null)) {
            return domainEvents;
        }

        // Enemies move only when the hero was not hit by the first contact check.
        if (!enemyHit) {
            moveEnemies(session);

            resolveContact(session, domainEvents);

            if (endIfOver(session, domainEvents, null, null)) {
                return domainEvents;
            }
        }
 
        // The world may spawn a gem
        spawnGemIfDue(session, domainEvents);
        session.advanceTurn();

        return domainEvents;
    }
 
    /** Picks up every gem on the hero's cell. Returns the collected gem, or {@code null} if none. */
    private Gem collectGem(Hero hero, List<Gem> gems, String id, List<DomainEvent> domainEvents) {
        for (Gem gem : gems) {
            if (gem.getLocation().equals(hero.getPosition())) {
                hero.gainLife();

                emit(domainEvents, new GemCollected(id));

                return gem;
            }
        }
        return null;
    }
 
    /**
     * Costs one life if an enemy shares the hero's cell and restores every enemy
     * to its initial spawn position.
     *
     * @param session the game session whose hero and enemies are checked
     * @param domainEvents events produced during this turn
     * @return true when the hero was hit by an enemy
     */
    private boolean resolveContact(GameSession session, List<DomainEvent> domainEvents) {
        Position at = session.getHero().getPosition();

        for (Enemy enemy : session.getEnemies()) {
            if (enemy.getPosition().equals(at)) {
                session.getHero().loseLife();
                session.resetEnemyPositions();

                emit(domainEvents, new EnemyHit(session.getId()));

                return true;
            }
        }

        return false;
    }
 
    /**
     * Ends the game if the hero is out of lives, or stands on the exit it just stepped
     * onto. Counts the turn when it does.
     *
     * @return {@code true} if the game ended and the turn must stop here
     */
    private boolean endIfOver(GameSession session, List<DomainEvent> domainEvents, Cell steppedOn, Position target) {
        Hero hero = session.getHero();

        if (!hero.isAlive()) {
            finish(session, domainEvents, GameState.LOST);
            return true;
        }
        if (steppedOn != null && steppedOn.getType() == CellType.EXIT
                && hero.getPosition().equals(target)) {
            finish(session, domainEvents, GameState.WON);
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
    private void finish(GameSession session, List<DomainEvent> domainEvents, GameState result) {
        session.advanceTurn();
        session.end(result);

        DomainEvent domainEvent;

        if (result == GameState.WON)  domainEvent = new Won(session.getId(), session.getElapsed().toMillis());
        else domainEvent = new Lost(session.getId(), session.getElapsed().toMillis());

        emit(domainEvents, domainEvent);
 
        Hero hero = session.getHero();

        emit(domainEvents, new Result(hero.getGems(), session.getTurn(),session.getEndTime(), hero.getLives(), session.getElapsed().toMillis(), session.getId()));
    }
 
    /**
     * Moves each enemy one cell as its strategy decides. The engine itself refuses a
     * target that is off the grid, forbidden to enemies or held by another enemy, so a
     * faulty strategy cannot break the rules. A refused enemy stays where it is.
     */
    private void moveEnemies(GameSession session) {
        Maze maze = session.getMaze();
        Position heroAt = session.getHero().getPosition();

        for (Enemy enemy : session.getEnemies()) {
            Position next = enemy.nextMove(maze, heroAt);

            if (next == null || !maze.allowsEnemy(next)) {
                continue;
            }

            boolean occupied = false;

            for (Enemy other : session.getEnemies()) {
                if (other != enemy && other.getPosition().equals(next)) {
                    occupied = true;
                    break;
                }
            }

            if (!occupied) {
                enemy.move(next);
            }
        }
    }

 
    /**
     * With probability {@code gemRate}, and while fewer than {@code maxGems} lie on the
     * board, puts a gem on a random free floor cell. The random source is always
     * consulted in the same order, so a seeded game replays identically.
     */
    private void spawnGemIfDue(GameSession session, List<DomainEvent> domainEvents) {
        if (session.getGems().size() >= session.getMaxGems()) {
            return;
        }

        if (session.getRandom().nextDouble() >= session.getGemRate()) {
            return;
        }

        Maze maze = session.getMaze();
        boolean hasFreeCell = false;

        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Position p = new Position(x, y);

                if (maze.getCell(p).getType() == CellType.FLOOR && isFree(session, p)) {
                    hasFreeCell = true;
                    break;
                }
            }

            if (hasFreeCell) {
                break;
            }
        }

        if (!hasFreeCell) {
            return;
        }

        Gem gem = session.getLevelFactory().createGem();

        session.addGem(gem);

        emit(domainEvents, new GemSpawned(session.getId(), gem.getLocation()));
    }
 
    /** A cell is free when neither the hero, an enemy nor a gem is on it. */
    private boolean isFree(GameSession session, Position p) {
        if (p.equals(session.getHero().getPosition()) || enemyAt(session, p)) {
            return false;
        }

        for (Gem g : session.getGems()) {
            if (g.getLocation().equals(p)) {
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
 
    /** Records an event in the turn's list and delivers it to the listeners. */
    private void emit(List<DomainEvent> domainEvents, DomainEvent domainEvent) {
        domainEvents.add(domainEvent);

        publisher.publish(domainEvent);
    }
}
