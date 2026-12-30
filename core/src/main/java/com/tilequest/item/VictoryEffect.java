package com.tilequest.item;

import com.tilequest.entity.Boss;
import com.tilequest.entity.Entity;
import com.tilequest.world.World;

/** Effet du trésor : fait gagner la partie, une fois le boss de la carte battu. */
public class VictoryEffect implements ItemEffect {

    /** Refuse tant qu'il reste un boss vivant sur la carte. */
    @Override
    public boolean canApply(World world) {
        for (Entity entity : world.getMap().getEntities()) {
            if (entity instanceof Boss && !((Boss) entity).isDead()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void apply(World world) {
        world.win();
    }
}
