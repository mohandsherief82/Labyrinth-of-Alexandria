package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.creation.LevelContentFactory;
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
    private final String id = UUID.randomUUID().toString();

    /**
     * -- GETTER --
     *  Gives the maze of this game.
     *
     * @return the maze, shared and never replaced
     */
    @Getter
    private final Maze maze;
    @Getter
    private final Level level;

    /**
     * -- GETTER --
     *  Gives the source of randomness for this game.
     *
     * @return the random source supplied at creation
     */
    @Getter
    private final RandomSource random;

    /**
     * -- GETTER --
     *  Gives the hero of this game.
     *
     * @return the hero
     */
    @Getter
    private final Hero hero;

    /**
     * -- GETTER --
     *  Gives the number of enemies this session was configured to have.
     *
     * @return the configured enemy count
     */
    @Getter
    private final int enemyCount;
    /**
     * -- GETTER --
     *  Gives the most gems allowed on the board at once.
     *
     * @return the gem limit
     */
    @Getter
    private final int maxGems;

    /**
     * -- GETTER --
     *  Gives the probability of a gem spawning each turn.
     *
     * @return a probability from 0 to 1
     */
    @Getter
    private final double gemRate;

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Gem> gems = new ArrayList<>();

    private final LevelContentFactory factory;

    // Used to indicate possible positions where a gem can get spawned.
    private final List<Position> candidates = new ArrayList<>();
    
    @Getter
    private final Instant start;
    @Getter
    private  GameState state = GameState.IN_PROGRESS;
    @Getter
    private int turn = 0;
    /**
     * -- GETTER --
     *  Gives the moment the game ended.
     *
     * @return the end time, or {@code null} while the game is still in progress
     */
    @Getter
    private Instant endTime;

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
     */
    public GameSession(Maze maze, Level level, RandomSource random,Hero hero, int maxGems, double gemRate,Enemy[] enemies,int enemycount,LevelContentFactory factory) {
        this.maze = Objects.requireNonNull(maze);
        this.level = Objects.requireNonNull(level);

        this.random = Objects.requireNonNull(random);

        this.hero = Objects.requireNonNull(hero);

        Objects.requireNonNull(enemies);

        for (Enemy e : enemies) {
            this.enemies.add(Objects.requireNonNull(e));
        }

        this.start=Instant.now();

        this.maxGems = maxGems;
        this.gemRate = gemRate;

        this.enemyCount=enemycount;
        this.factory=factory;

        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Position pos = new Position(x, y);

                if (Objects.equals(maze.getCell(pos).getType(), "FLOOR")){
                    candidates.add(pos);
                }
            }
        }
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
}
