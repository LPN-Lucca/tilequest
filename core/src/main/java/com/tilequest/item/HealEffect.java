package com.tilequest.item;

import com.tilequest.world.World;

/** Effet qui rend des points de vie au héros. */
public class HealEffect implements ItemEffect {

    // Points de vie rendus
    private final int amount;

    /** Crée le soin avec le nombre de points de vie rendus. */
    public HealEffect(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Le soin doit être positif");
        }
        this.amount = amount;
    }

    @Override
    public void apply(World world) {
        world.getHero().heal(amount);
    }
}
