package com.tilequest.move;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Monster;
import com.tilequest.world.World;

/** Déplacement qui poursuit le héros quand il est assez près. */
public class ChaseMove implements MoveStrategy {

    // Distance à laquelle le monstre voit le héros, en pixels
    private final float range;

    /** Crée la poursuite avec sa distance de vue. */
    public ChaseMove(float range) {
        if (range <= 0) {
            throw new IllegalArgumentException("La distance de vue doit être positive");
        }
        this.range = range;
    }

    @Override
    public Vector2 chooseDirection(Monster monster, float delta, World world) {
        Rectangle heroBounds = world.getHero().getBounds();
        Vector2 monsterCenter = monster.getBounds().getCenter(new Vector2());
        Vector2 toHero = heroBounds.getCenter(new Vector2()).sub(monsterCenter);

        // Trop loin, ou déjà contre le héros : le monstre ne bouge pas
        if (toHero.len() > range || monster.getBounds().overlaps(heroBounds)) {
            return new Vector2();
        }
        return toHero;
    }
}
