
package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Position;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CellTest {

    @Test
    @DisplayName("floor allows everyone")
    void testFloor() {
        Cell cell = new Floor(new Position(1, 1));

        assertTrue(cell.isWalkable());
        assertTrue(cell.allowsEnemy());
        assertEquals(CellType.FLOOR, cell.getType());
    }

    @Test
    @DisplayName("wall blocks everyone")
    void testWall() {
        Cell cell = new Wall(new Position(1, 1));

        assertFalse(cell.isWalkable());
        assertFalse(cell.allowsEnemy());
        assertEquals(CellType.WALL, cell.getType());
    }

    @Test
    @DisplayName("entrance allows everyone")
    void testEntrance() {
        Cell cell = new Entrance(new Position(1, 1));

        assertTrue(cell.isWalkable());
        assertTrue(cell.allowsEnemy());
        assertEquals(CellType.ENTRANCE, cell.getType());
    }

    @Test
    @DisplayName("exit is identified as an exit cell")
    void testExit() {
        Hero hero = new Hero(new Position(0, 0));
        Cell exit = new Exit(new Position(1, 0));

        hero.move(exit);

        assertEquals(new Position(1, 0), hero.getPosition());
        assertEquals(CellType.EXIT, exit.getType());
    }

    @Test
    @DisplayName("well removes a life and returns the hero to the entrance")
    void testWell() {
        Position entrance = new Position(0, 0);
        Hero hero = new Hero(3, entrance);
        Cell well = new Well(new Position(1, 0));

        hero.move(well);

        assertEquals(2, hero.getLives());
        assertEquals(entrance, hero.getPosition());
        assertFalse(well.allowsEnemy());
        assertTrue(well.isWalkable());
        assertEquals(CellType.WELL, well.getType());
    }

    @Test
    @DisplayName("loophole teleports the hero to its partner")
    void testLoopholeTeleport() {
        Position partner = new Position(5, 5);
        Hero hero = new Hero(new Position(0, 0));
        Cell loophole = new Loophole(new Position(1, 0), partner);

        hero.move(loophole);

        assertEquals(partner, hero.getPosition());
        assertTrue(loophole.isWalkable());
        assertFalse(loophole.allowsEnemy());
        assertEquals(CellType.LOOPHOLE, loophole.getType());
    }
}
