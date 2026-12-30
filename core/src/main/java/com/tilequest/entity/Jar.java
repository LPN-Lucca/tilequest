package com.tilequest.entity;

import com.tilequest.world.World;

/** Un vase : il bloque le passage jusqu'à ce que le héros le casse. */
public class Jar extends Entity {

    // Image des morceaux
    private final String brokenSprite;

    // État : temps pendant lequel les morceaux restent au sol, en secondes
    private boolean broken;
    private float timeLeft;

    /** Crée un vase, avec l'image et la durée de ses morceaux. */
    public Jar(String type, String sprite, float x, float y, float width, float height, String brokenSprite,
               float brokenTime) {
        super(type, sprite, x, y, width, height);
        if (brokenTime < 0) {
            throw new IllegalArgumentException("La durée ne peut pas être négative");
        }
        this.brokenSprite = brokenSprite;
        this.timeLeft = brokenTime;
    }

    /** Se casse au premier coup. */
    @Override
    public void onAttacked(int amount, World world) {
        broken = true;
    }

    /** Une fois cassé, disparaît quand le temps est écoulé. */
    @Override
    public void update(float delta, World world) {
        if (broken) {
            timeLeft -= delta;
            if (timeLeft <= 0) {
                remove();
            }
        }
    }

    /** Bloque le passage tant qu'il est entier. */
    @Override
    public boolean isSolid() {
        return !broken;
    }

    /** Renvoie l'image à dessiner : le vase ou ses morceaux. */
    @Override
    public String getSprite() {
        return broken ? brokenSprite : super.getSprite();
    }
}
