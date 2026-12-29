package com.tilequest.entity;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.move.MoveStrategy;
import com.tilequest.world.World;

/** Un monstre : sa façon de bouger est donnée par une MoveStrategy (patron Strategy). */
public class Monster extends Creature {

    private final MoveStrategy move;

    // Vie retirée au héros à chaque contact
    private final int contactDamage;

    /** Crée un monstre avec sa façon de se déplacer et ses dégâts. */
    public Monster(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed,
                   MoveStrategy move, int contactDamage) {
        super(type, sprite, x, y, width, height, maxHp, speed);
        if (move == null) {
            throw new IllegalArgumentException("Un monstre a besoin d'un déplacement");
        }
        if (contactDamage < 0) {
            throw new IllegalArgumentException("Les dégâts ne peuvent pas être négatifs");
        }
        this.move = move;
        this.contactDamage = contactDamage;
    }

    /** Laisse la stratégie choisir la direction. */
    @Override
    protected Vector2 chooseDirection(float delta, World world) {
        return move.chooseDirection(this, delta, world);
    }

    /** Blesse le héros, sauf si le monstre vient de mourir. */
    @Override
    public void onTouchHero(World world) {
        if (!isDead()) {
            world.getHero().damage(contactDamage);
        }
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
