package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.creation.factories.LevelContentFactory;
import lombok.Getter;

import java.time.Instant;
import java.time.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * One running game: the maze, the hero, the enemies, the gems on the board and the
 * progress of the game. The session only holds state; the turn rules live in the engine.
 * It is not thread-safe, so callers must not play two turns of one session at once.
 */
public class GameSession {

    /**
     * -- GETTER --
     *  Gives the unique id that the REST API uses to find this game.
     *
     * @return the id, generated when the session was created
     */
    @Getter
    final String id = UUID.randomUUID().toString();

    /**
     * -- GETTER --
     *  Gives the maze of this game.
     *
     * @return the maze, shared and never replaced
     */
    @Getter
    Maze maze;
    @Getter
    final Level level;

    /**
     * -- GETTER --
     *  Gives the source of randomness for this game.
     *
     * @return the random source supplied at creation
     */
    @Getter
    final RandomSource random;

    /**
     * -- GETTER --
     *  Gives the hero of this game.
     *
     * @return the hero
     */
    @Getter
    Hero hero;

    /**
     * -- GETTER --
     *  Gives the number of enemies this session was configured to have.
     *
     * @return the configured enemy count
     */
    @Getter
    int enemyCount;
    /**
     * -- GETTER --
     *  Gives the most gems allowed on the board at once.
     *
     * @return the gem limit
     */
    @Getter
    final int maxGems;

    /**
     * -- GETTER --
     *  Gives the probability of a gem spawning each turn.
     *
     * @return a probability from 0 to 1
     */
    @Getter
    final double gemRate;

    final List<Enemy> enemies = new ArrayList<>();
    final List<Position> initialEnemyPositions = new ArrayList<>();
    final List<Gem> gems = new ArrayList<>();

    final LevelContentFactory factory;
    
    @Getter
    Instant start;
    @Getter
    GameState state = GameState.IN_PROGRESS;
    @Getter
    int turn = 0;
    /**
     * -- GETTER --
     *  Gives the moment the game ended.
     *
     * @return the end time, or {@code null} while the game is still in progress
     */
    @Getter
    Instant endTime;

    /**
     * Creates a session that has not started its first turn.
     *
     * @param maze       the maze to play
     * @param level      the difficulty
     * @param random     the source of all randomness in this game
     * @param hero       the hero, standing on the entrance
     * @param enemies    the enemies, already placed on cells that allow enemies; the
     *                   array is copied, so later changes to it do not affect the session
     * @param maxGems    the most gems allowed on the board at once
     * @param gemRate    the probability of a gem spawning each turn, from 0 to 1
     * @throws NullPointerException if any object argument, or any enemy, is null
     * @param enemycount number of enemies
     * @param factory    level content factory
     */
    public GameSession(Maze maze, Level level, RandomSource random, Hero hero, int maxGems, double gemRate, Enemy[] enemies, int enemycount, LevelContentFactory factory) {
        this.maze = Objects.requireNonNull(maze);
        this.level = Objects.requireNonNull(level);

        this.random = Objects.requireNonNull(random);

        this.hero = Objects.requireNonNull(hero);

        Objects.requireNonNull(enemies);

        for (Enemy e : enemies) {
            this.enemies.add(Objects.requireNonNull(e));
            initialEnemyPositions.add(e.getPosition());
        }

        this.start = Instant.now();

        this.maxGems = maxGems;
        this.gemRate = gemRate;

        this.enemyCount=enemycount;
        this.factory=factory;
    }

    /**
     * Gives the time played. It grows while the game is in progress and stops
     * growing once the game has ended.
     *
     * @return the time from the start of the session to its end, or to now if the
     *         game is still in progress
     */
    public Duration getElapsed() {
        return Duration.between(start, endTime != null ? endTime : Instant.now());
    }

    /**
     * Gives the enemies currently in the game.
     *
     * @return a snapshot copy; changing it does not change the session
     */
    public List<Enemy> getEnemies() { return List.copyOf(enemies); }

    /**
     * Gives the gems currently lying on the board.
     *
     * @return a snapshot copy; changing it does not change the session
     */
    public List<Gem> getGems() { return List.copyOf(gems); }
    
  /**
     * Gives the factory the engine uses to create gems.
     *
     * @return the level's content factory, never {@code null}
     */
    public LevelContentFactory getLevelFactory() { return factory; }
 
    /**
     * Puts a gem on the board.
     *
     * @param gem the gem, lying on a free floor cell
     */
    public void addGem(Gem gem) {
        gems.add(gem);
     }

    /**
     * Removes a gem after the hero collects it.
     *
     * @param gem the gem to remove
     */
    public void removeGem(Gem gem) {
        gems.remove(gem);
    }

    /**
     * Counts one more completed turn. Call it only for moves that were accepted,
     * since a rejected move does not consume a turn.
     */
    public void advanceTurn() { turn++; }
    
    /**
     * Returns the hero's current position.
     *
     * @return the hero position
     */
    public Position getHeroPos(){
        return hero.getPosition();
    }

     /**
     * Ends the game with a result. After this the engine must refuse further moves.
     *
     * @param result {@link GameState#WON} or {@link GameState#LOST}
     * @throws IllegalArgumentException if the result is {@code IN_PROGRESS}
     * @throws IllegalStateException    if the game has already ended
     */
    public void end(GameState result) {
        if (result == GameState.IN_PROGRESS) {
            throw new IllegalArgumentException("A finished game must be WON or LOST");
        }
        if (state != GameState.IN_PROGRESS) {
            throw new IllegalStateException("The game has already ended");
        }
        state = result;
        endTime = Instant.now();
    }

    /**
     * Restores every enemy to the position where it spawned at the start of the game.
     * This is used after enemy contact and during a full game restart.
     */
    public void resetEnemyPositions() {
        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).move(initialEnemyPositions.get(i));
        }
    }

    /**
     * Restores the session to its initial state.
     */
    public void reset() {
        hero.reset();
        resetEnemyPositions();

        gems.clear();
        turn = 0;
        state = GameState.IN_PROGRESS;
        endTime = null;
        start = Instant.now();
    }
}
