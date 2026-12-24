package com.tilequest.move;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Monster;
import com.tilequest.world.World;

/** Façon de se déplacer d'un monstre. Applique le patron Strategy. */
public interface MoveStrategy {

    /** Choisit où va le monstre pendant cette image (vecteur nul pour rester sur place). */
    Vector2 chooseDirection(Monster monster, float delta, World world);
}
