package com.tilequest.entity;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.move.MoveStrategy;
import com.tilequest.world.World;

/** Un monstre : sa façon de bouger est donnée par une MoveStrategy (patron Strategy). */
public class Monster extends Creature {

    private final MoveStrategy move;

    /** Crée un monstre avec sa façon de se déplacer. */
    public Monster(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed,
                   MoveStrategy move) {
        super(type, sprite, x, y, width, height, maxHp, speed);
        if (move == null) {
            throw new IllegalArgumentException("Un monstre a besoin d'un déplacement");
        }
        this.move = move;
    }

    /** Laisse la stratégie choisir la direction. */
    @Override
    protected Vector2 chooseDirection(float delta, World world) {
        return move.chooseDirection(this, delta, world);
    }

    /** Perd de la vie, et disparaît de la carte s'il n'en a plus. */
    @Override
    public void onAttacked(int amount) {
        damage(amount);
        if (isDead()) {
            remove();
        }
    }
}
