package com.tilequest.item;

import com.tilequest.world.World;

/** Ce que fait un objet quand le héros le ramasse. Applique le patron Strategy. */
public interface ItemEffect {

    /** Applique l'effet de l'objet à la partie. */
    void apply(World world);
}
