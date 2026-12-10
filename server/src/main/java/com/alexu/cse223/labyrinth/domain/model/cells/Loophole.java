package com.alexu.cse223.labyrinth.domain.model.cells;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * A collapsed passage that teleports the hero to its partner without costing a
 * life. Enemies never enter it.
 */
public final class Loophole extends BaseCell {
    private final Position partner;

    /**
     * Creates one end of a loophole pair.
     *
     * @param pos     the position of this loophole
     * @param partner the position the hero is sent to
     */
    public Loophole(Position pos, Position partner) {
        super(pos);
        this.partner = partner;
    }

    @Override
    public boolean allowsEnemy() {
        return false;
    }

    @Override
    public void playerEffect(Hero player) {
        player.teleport(partner);
    }

    @Override
    public CellType getType() {
        return CellType.LOOPHOLE;
    }
}
