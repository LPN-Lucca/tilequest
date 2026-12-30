package com.tilequest.move;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Monster;
import com.tilequest.world.World;

/** Déplacement qui garde une zone : le monstre attaque si le héros y entre, puis retourne à son poste. */
public class GuardMove implements MoveStrategy {

    // Distance à laquelle le monstre se considère arrivé à son poste, en pixels
    private static final float ARRIVAL_DISTANCE = 2;

    // Rayon de la zone gardée, en pixels
    private final float range;

    // Centre de la zone : la position du monstre au départ
    private Vector2 post;

    /** Crée la garde avec le rayon de la zone. */
    public GuardMove(float range) {
        if (range <= 0) {
            throw new IllegalArgumentException("Le rayon de la zone doit être positif");
        }
        this.range = range;
    }

    @Override
    public Vector2 chooseDirection(Monster monster, float delta, World world) {
        Rectangle heroBounds = world.getHero().getBounds();
        Vector2 heroCenter = heroBounds.getCenter(new Vector2());
        Vector2 center = monster.getBounds().getCenter(new Vector2());
        if (post == null) {
            post = new Vector2(center);
        }

        // Le héros est dans la zone : on le poursuit, sauf si on le touche déjà
        if (heroCenter.dst(post) <= range) {
            return monster.getBounds().overlaps(heroBounds) ? new Vector2() : heroCenter.sub(center);
        }
        // Sinon, on retourne au poste
        return center.dst(post) <= ARRIVAL_DISTANCE ? new Vector2() : new Vector2(post).sub(center);
    }
}
