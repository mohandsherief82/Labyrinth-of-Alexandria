package com.alexu.cse223.labyrinth.domain.events;

/**
 * Domain event emitted when an enemy moves onto the hero's cell (or vice versa),
 * causing the hero to lose a life.
 */
public class EnemyHit extends DomainEvent {

    /**
     * Creates an EnemyHit event with the given game session id.
     *
     * @param id the game session id
     */
    public EnemyHit(String id) {
        super(id);
    }

    @Override
    public String getType(){
        return "enemy hit";
    }

    @Override
    public String summary() {
        return String.format(
                "Game[%s]: User touched an enemy",
                gameId);
    }
}
