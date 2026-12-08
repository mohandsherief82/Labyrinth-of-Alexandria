package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.adapter.JsonMazeAdapter;
import com.alexu.cse223.labyrinth.domain.adapter.MazeFormatAdapter;
import com.alexu.cse223.labyrinth.domain.adapter.TextMazeAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Collects the settings of a game and assembles a {@link GameSession} from them.
 * Gem rate, gem limit and enemy count have defaults; the other settings are required.
 * A builder is not thread-safe and should be used for one session at a time.
 */
public class SessionBuilder implements SessionBuilderInt {

    private static final double DEFAULT_GEM_RATE = 0.15;
    private static final int DEFAULT_MAX_GEMS = 3;
    private static final int DEFAULT_ENEMY_COUNT = 2;

    private String playerName;
    
    //should the maze here use the maze builder in the session builder or the maze builder will be called from outside and its maze will be supplied to the session builder?
    private Maze maze;
    private RandomSource random;
    private Hero hero;
    private Level level;
    private int enemyCount = DEFAULT_ENEMY_COUNT;
    private int maxGems = DEFAULT_MAX_GEMS;
    private double gemRate = DEFAULT_GEM_RATE;
    private Enemy[] enemies;
    private LevelContentFactory factory;
    private LevelRegistry registry = LevelRegistryImpl.getInstance(); 

    /**
     * Sets the player's name.
     *
     * @param name the name to show for this game; must not be blank
     * @return this builder
     * @throws IllegalArgumentException if the name is null or blank
     */
    @Override
    public SessionBuilderInt setPlayerName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        this.playerName = name.trim();
        return this;
    }

    /**
     * Sets the maze to play. The builder only stores it and does not inspect it.
     *
     * @param maze the maze, which must already be validated by its loader
     * @return this builder
     */
    @Override
    public SessionBuilderInt setMaze(Maze maze) {
        this.maze = maze;
        return this;
    }

    /**
     * Sets the maze dimentions to generate{@link MazeGenerator} a maze to play. The builder only stores it and does not inspect it.
     *it deletes the generator after generation
     *
     * @param width the maze width
     * @param  lenght the maze hieght 
     * @return this builder
     */
    public SessionBuilderInt setMaze(int width,int lenght){
        requireSet(random,"reandom source");
        MazeGenerator generator_rex =new MazeGenerator(random);
        this.maze=generator_rex.generate(width, lenght);
        generator_rex=null;
        return this;
    }
    
    
    /**
 * Loads a maze from its file contents and sets it. Content whose first non-blank
 * character is {@code '{'} or {@code '['} is read as JSON; anything else is read
 * as the text format. The adapter builds and validates the maze, so an invalid one
 * is rejected here.
 *
 * @param source the full contents of a maze file; must not be blank
 * @return this builder
 * @throws IllegalArgumentException if the source is {@code null} or blank
 * @throws RuntimeException         whatever the adapter throws for malformed or
 *                                  invalid mazes (for example an unreachable exit)
 */

public SessionBuilderInt setMaze(String source) {
    if (source == null || source.isBlank()) {
        throw new IllegalArgumentException("Maze source must not be blank");
    }
    char first = source.stripLeading().charAt(0);
    MazeFormatAdapter adapter = (first == '{' || first == '[') ? new JsonMazeAdapter() : new TextMazeAdapter();
    this.maze = adapter.load(source);
    adapter=null;
    return this;
}
    
    
    /**
     * Sets the source of all randomness (gem spawning, enemy moves). Use a seeded
     * source so the game can be replayed.
     *
     * @param source the random source, which must not be null
     * @return this builder
     * @throws NullPointerException if the source is null
     */
    @Override
    public SessionBuilderInt setRandom(RandomSource source) {
        this.random = Objects.requireNonNull(source, "source");
        return this;
    }

    /**
     * Sets the hero for this session using the maze entrance
     *
     *
     *
     * @param lives the number of lives for hero (between 3 and 5 other wise fallback to default value)
     * @return this builder
     * @throws NullPointerException if the maze is null
     */
    @Override
    public SessionBuilderInt setHero(int lives) {
        requireSet( maze,  "maze");
        
        if ((lives>2)&&(lives<6)){
        this.hero = new HeroImp(lives,maze.getEntrance());}
        
        else{
            this.hero= new HeroImp(maze.getEntrance());
        }
        return this;
    }

    /**
     * Sets how many enemies the session starts with.
     *
     * @param count the number of enemies; at least 2 as the handout requires
     * @return this builder
     * @throws IllegalArgumentException if the count is less than 2
     */
    @Override
    public SessionBuilderInt setEnemyCount(int count) {
        if (count < 2) {
            throw new IllegalArgumentException("At least 2 enemies are required");
        }
        this.enemyCount = count;
        return this;
    }

    /**
     * Sets the most gems that may lie on the board at once.
     *
     * @param gems the limit; zero disables gems
     * @return this builder
     * @throws IllegalArgumentException if the limit is negative
     */
    @Override
    public SessionBuilderInt setMaxGems(int gems) {
        if (gems < 0) {
            throw new IllegalArgumentException("Gem limit must not be negative");
        }
        this.maxGems = gems;
        return this;
    }

    /**
     * Sets the probability that a gem spawns at the end of a turn.
     *
     * @param rate a probability from 0 to 1 inclusive
     * @return this builder
     * @throws IllegalArgumentException if the rate is outside that range
     */
    @Override
    public SessionBuilderInt setGemRate(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("Gem rate must be between 0 and 1");
        }
        this.gemRate = rate;
        return this;
    }

    /**
     * Sets the difficulty, which decides how the enemies move.
     *
     * @param difficullity the level, which must not be null
     * @return this builder
     * @throws NullPointerException if the level is null
     */
    @Override
    public SessionBuilderInt setLevel(Level difficullity) {
        this.level = Objects.requireNonNull(difficullity, "difficullity");
        
        factory=registry.getFactory(difficullity);
        if (factory==null) factory= new HardLevelFactory();
        
        return this;
    }
    
   
    
/**
 * Creates the enemies and places each on its own random cell. A cell qualifies if
 * enemies may enter it (never a wall, well or loophole) and it is not the entrance,
 * so the hero is not hit on the first turn. Positions come from the session's random
 * source, so the same seed gives the same layout. Any enemies from an earlier call
 * are discarded.
 *
 * @return this builder
 * @throws IllegalStateException if the maze, random source or level factory is not
 *                               set, or the maze has fewer eligible cells than
 *                               enemies
 */
@Override
public SessionBuilderInt addEnemies() {
    requireSet(maze, "maze");
    requireSet(random, "random source");
    requireSet(level, "level factory");

    List<Position> candidates = new ArrayList<>();
    for (int y = 0; y < maze.getHeight(); y++) {
        for (int x = 0; x < maze.getWidth(); x++) {
            Position pos = new Position(x, y);
            if (maze.getCell(pos).allowsEnemy() && !pos.equals(maze.getEntrance())) {
                candidates.add(pos);
            }
        }
    }
    if (candidates.size() < enemyCount) {
        throw new IllegalStateException("Maze has only " + candidates.size()
                + " cells for " + enemyCount + " enemies");
    }

     enemies = new Enemy[enemyCount];          // fresh array, discards any earlier one
    for (int i = 0; i < enemyCount; i++) {
        Position pos = candidates.remove(random.nextInt(candidates.size()));
        enemies[i] = factory.createEnemy(pos);
    }
    return this;
}


    /**
     * Assembles the session from the collected settings.
     *
     * @return a new session ready for its first turn
     * @throws IllegalStateException if the player name, maze, random source, hero
     *                               or level has not been set
     */
    @Override
    public GameSessionInt build() {
        requireSet(playerName, "player name");
        requireSet(maze, "maze");
        requireSet(random, "random source");
        requireSet(hero, "hero");
        requireSet(level, "level");
        requireSet(enemies, "enemies list");
        
        return new GameSession(playerName, maze, level, random, hero, maxGems, gemRate,enemies,enemyCount,factory);
    }

    private static void requireSet(Object value, String what) {
        if (value == null) {
            throw new IllegalStateException("Cannot build a session without a " + what);
        }
    }
}