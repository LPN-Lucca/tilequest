package com.tilequest.move;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Monster;
import com.tilequest.world.Direction;
import com.tilequest.world.World;

/** Déplacement en aller-retour : le monstre fait demi-tour au bout du trajet ou contre un mur. */
public class PatrolMove implements MoveStrategy {

    // Direction de l'aller et longueur du trajet, en pixels
    private final Direction direction;
    private final float distance;

    // État
    private Vector2 start;
    private Vector2 lastPosition;
    private boolean goingBack;

    /** Crée la patrouille avec la direction de l'aller et la longueur du trajet. */
    public PatrolMove(Direction direction, float distance) {
        if (direction == null || distance <= 0) {
            throw new IllegalArgumentException("Une patrouille a besoin d'une direction et d'une distance positive");
        }
        this.direction = direction;
        this.distance = distance;
    }

    @Override
    public Vector2 chooseDirection(Monster monster, float delta, World world) {
        Vector2 position = new Vector2(monster.getBounds().x, monster.getBounds().y);
        if (start == null) {
            start = position;
        }

        // Distance parcourue depuis le départ, dans le sens de l'aller
        float progress = (position.x - start.x) * direction.getDx() + (position.y - start.y) * direction.getDy();
        // Pas bougé depuis l'image précédente = contre un mur
        boolean blocked = position.equals(lastPosition);
        if (goingBack) {
            goingBack = progress > 0 && !blocked;
        } else {
            goingBack = progress >= distance || blocked;
        }
        lastPosition = position;

        int way = goingBack ? -1 : 1;
        return new Vector2(direction.getDx() * way, direction.getDy() * way);
    }
}
