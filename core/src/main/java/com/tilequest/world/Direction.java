package com.tilequest.world;

import com.badlogic.gdx.math.Vector2;

/** Les quatre directions du clavier et du regard des créatures. */
public enum Direction {
    UP(0, 1),
    DOWN(0, -1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    // Déplacement d'une case dans cette direction (l'axe y monte vers le haut)
    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Renvoie la direction la plus proche d'un mouvement : l'axe le plus grand l'emporte. */
    public static Direction fromVector(Vector2 movement) {
        // En diagonale parfaite, on regarde sur le côté
        if (Math.abs(movement.x) >= Math.abs(movement.y)) {
            return movement.x > 0 ? RIGHT : LEFT;
        }
        return movement.y > 0 ? UP : DOWN;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }
}
