package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * One running game: the maze, the hero, the enemies, the gems on the board and the
 * progress of the game. The session only holds state; the turn rules live in the engine.
 * It is not thread-safe, so callers must not play two turns of one session at once.
 */
public class GameSession implements GameSessionInt {

    private final String id = UUID.randomUUID().toString();
    private final String playerName;
    private final Maze maze;
    private final Level level;
    private final RandomSource random;
    private final Hero hero;
    private final int enemyCount;
    private final int maxGems;
    private final double gemRate;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Gem> gems = new ArrayList<>();

    private GameState state = GameState.IN_PROGRESS;
    private int turn = 0;

    /**
     * Creates a session that has not started its first turn. Enemies are not created
     * here; the factory that knows the maze layout adds them with {@link #addEnemy}.
     *
     * @param playerName the player's name
     * @param maze       the maze to play
     * @param level      the difficulty
     * @param random     the source of all randomness in this game
     * @param hero       the hero, standing on the entrance
     * @param enemyCount how many enemies should be added
     * @param maxGems    the most gems allowed on the board at once
     * @param gemRate    the probability of a gem spawning each turn, from 0 to 1
     * @throws NullPointerException if any object argument is null
     */
    public GameSession(String playerName, Maze maze, Level level, RandomSource random,
                       Hero hero, int enemyCount, int maxGems, double gemRate) {
        this.playerName = Objects.requireNonNull(playerName);
        this.maze = Objects.requireNonNull(maze);
        this.level = Objects.requireNonNull(level);
        this.random = Objects.requireNonNull(random);
        this.hero = Objects.requireNonNull(hero);
        this.enemyCount = enemyCount;
        this.maxGems = maxGems;
        this.gemRate = gemRate;
    }

    @Override
    public GameState getState() { return state; }

    @Override
    public Level getLevel() { return level; }

    @Override
    public int getTurn() { return turn; }

    /**
     * Gives the unique id that the REST API uses to find this game.
     *
     * @return the id, generated when the session was created
     */
    public String getId() { return id; }

    /**
     * Gives the name of the player.
     *
     * @return the player's name
     */
    public String getPlayerName() { return playerName; }

    /**
     * Gives the maze of this game.
     *
     * @return the maze, shared and never replaced
     */
    public Maze getMaze() { return maze; }

    /**
     * Gives the hero of this game.
     *
     * @return the hero
     */
    public Hero getHero() { return hero; }

    /**
     * Gives the source of randomness for this game.
     *
     * @return the random source supplied at creation
     */
    public RandomSource getRandom() { return random; }

    /**
     * Gives the number of enemies this session was configured to have.
     *
     * @return the configured enemy count
     */
    public int getEnemyCount() { return enemyCount; }

    /**
     * Gives the most gems allowed on the board at once.
     *
     * @return the gem limit
     */
    public int getMaxGems() { return maxGems; }

    /**
     * Gives the probability of a gem spawning each turn.
     *
     * @return a probability from 0 to 1
     */
    public double getGemRate() { return gemRate; }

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
     * Adds an enemy to the game.
     *
     * @param enemy the enemy, standing on a cell that allows enemies
     */
    public void addEnemy(Enemy enemy) { enemies.add(Objects.requireNonNull(enemy)); }

    /**
     * Puts a gem on the board.
     *
     * @param gem the gem, lying on a free floor cell
     */
    public void addGem(Gem gem) { gems.add(Objects.requireNonNull(gem)); }

    /**
     * Removes a gem after the hero collects it.
     *
     * @param gem the gem to remove
     * @return {@code true} if the gem was on the board
     */
    public boolean removeGem(Gem gem) { return gems.remove(gem); }

    /**
     * Counts one more completed turn. Call it only for moves that were accepted,
     * since a rejected move does not consume a turn.
     */
    public void advanceTurn() { turn++; }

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
    }
}