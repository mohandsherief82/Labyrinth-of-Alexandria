
package com.alexu.cse223.labyrinth.domain.model;

import com.alexu.cse223.labyrinth.domain.model.cells.Floor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class HeroImpTest {

    @Test
    @DisplayName("gains a life and a gem")
    void testGainsLife() {
        HeroImp hero = new HeroImp(3, new Position(1, 1));

        hero.gainLife();

        assertEquals(4, hero.getLives());
        assertEquals(1, hero.getGems());
    }

    @Test
    @DisplayName("cannot have more than five lives")
    void testHaveMoreThanFiveLives() {
        HeroImp hero = new HeroImp(5, new Position(1, 1));

        hero.gainLife();

        assertEquals(5, hero.getLives());
    }

    @Test
    @DisplayName("loses a life and returns to the starting position")
    void testLosesLifeAndReturnsToStart() {
        HeroImp hero = new HeroImp(2, new Position(1, 1));

        hero.teleport(new Position(3, 3));
        hero.loseLife();

        assertEquals(1, hero.getLives());
        assertEquals(new Position(1, 1), hero.getPosition());
    }

    @Test
    @DisplayName("dies when lives reach zero")
    void testDiesWhenLivesReachZero() {
        HeroImp hero = new HeroImp(1, new Position(1, 1));

        hero.loseLife();

        assertFalse(hero.isAlive());
    }

    @Test
    @DisplayName("moves and teleports")
    void testMovesAndTeleports() {
        HeroImp hero = new HeroImp(3, new Position(1, 1));

        hero.move(new Floor(new Position(2, 1)));
        assertEquals(new Position(2, 1), hero.getPosition());

        hero.teleport(new Position(4, 4));
        assertEquals(new Position(4, 4), hero.getPosition());
    }
}
