package com.tilequest.item;

import com.tilequest.world.World;

/** Effet qui ajoute des points au score de la partie. */
public class CoinEffect implements ItemEffect {

    // Points gagnés
    private final int points;

    /** Crée la pièce avec le nombre de points gagnés. */
    public CoinEffect(int points) {
        if (points <= 0) {
            throw new IllegalArgumentException("Une pièce doit rapporter des points");
        }
        this.points = points;
    }

    @Override
    public void apply(World world) {
        world.addScore(points);
    }
}
