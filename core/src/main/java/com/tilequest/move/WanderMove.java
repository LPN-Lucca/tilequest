package com.tilequest.move;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Monster;
import com.tilequest.world.Direction;
import com.tilequest.world.World;

import java.util.Random;

/** Déplacement au hasard : le monstre avance, fait une pause, puis repart ailleurs. */
public class WanderMove implements MoveStrategy {

    private final Random random = new Random();

    // Durée d'une marche ou d'une pause, en secondes
    private final float stepTime;

    // État
    private final Vector2 direction = new Vector2();
    private float timeLeft;
    private boolean walking;

    /** Crée le déplacement avec la durée de chaque marche et de chaque pause. */
    public WanderMove(float stepTime) {
        if (stepTime <= 0) {
            throw new IllegalArgumentException("La durée d'une marche doit être positive");
        }
        this.stepTime = stepTime;
    }

    @Override
    public Vector2 chooseDirection(Monster monster, float delta, World world) {
        timeLeft -= delta;
        if (timeLeft <= 0) {
            timeLeft = stepTime;
            walking = !walking;
            direction.setZero();
            if (walking) {
                Direction next = Direction.values()[random.nextInt(Direction.values().length)];
                direction.set(next.getDx(), next.getDy());
            }
        }
        return new Vector2(direction);
    }
}
