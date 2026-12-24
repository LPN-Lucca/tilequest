package com.tilequest.entity;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.world.Direction;
import com.tilequest.world.World;

/** Le personnage joué au clavier. */
public class Hero extends Creature {

    // Somme des directions demandées pendant l'image
    private final Vector2 wanted = new Vector2();

    // Vrai pendant l'image où le joueur appuie sur la touche pour parler
    private boolean interacting;

    /** Crée le héros. */
    public Hero(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed) {
        super(type, sprite, x, y, width, height, maxHp, speed);
    }

    /** Ajoute une direction demandée au clavier : deux touches à la fois donnent une diagonale. */
    public void addDirection(Direction direction) {
        if (direction == null) {
            throw new IllegalArgumentException("La direction ne peut pas être nulle");
        }
        wanted.add(direction.getDx(), direction.getDy());
    }

    /** Indique si le héros veut parler pendant cette image. */
    public void setInteracting(boolean interacting) {
        this.interacting = interacting;
    }

    public boolean isInteracting() {
        return interacting;
    }

    /** Renvoie les directions demandées pendant l'image, puis les oublie. */
    @Override
    protected Vector2 chooseDirection(float delta, World world) {
        Vector2 direction = new Vector2(wanted);
        wanted.setZero();
        return direction;
    }
}
