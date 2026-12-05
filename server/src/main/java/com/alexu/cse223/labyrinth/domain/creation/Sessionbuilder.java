package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.*;


public interface Sessionbuilder {
    Sessionbuilder setPlayerName(String name);
    Sessionbuilder setMaze(Maze maze);
    Sessionbuilder setRandom(RandomSource source);
    Sessionbuilder setHero(Hero player);
    Sessionbuilder setEnemyCount(int count);
    Sessionbuilder setMaxGems(int gems);
    Sessionbuilder setGemRate(double rate);
    Sessionbuilder setLevel(Level difficullity);
    GameSession build();
}