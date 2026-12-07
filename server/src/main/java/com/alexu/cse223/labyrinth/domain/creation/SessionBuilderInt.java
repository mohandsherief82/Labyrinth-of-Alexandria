package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.*;


public interface SessionBuilderInt {
    SessionBuilderInt setPlayerName(String name);
    SessionBuilderInt setMaze(Maze maze);
    SessionBuilderInt setRandom(RandomSource source);
    SessionBuilderInt setHero(Hero player);
    SessionBuilderInt setEnemyCount(int count);
    SessionBuilderInt setMaxGems(int gems);
    SessionBuilderInt setGemRate(double rate);
    SessionBuilderInt setLevel(Level difficullity);
    SessionBuilderInt addEnemies();
    
    GameSessionInt build();
}