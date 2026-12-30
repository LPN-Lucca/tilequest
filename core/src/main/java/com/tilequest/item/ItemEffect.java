package com.tilequest.item;

import com.tilequest.world.World;

/** Ce que fait un objet quand le héros le ramasse. Applique le patron Strategy. */
public interface ItemEffect {

    /** Indique si le héros peut ramasser l'objet maintenant. Oui par défaut. */
    default boolean canApply(World world) {
        return true;
    }

    /** Applique l'effet de l'objet à la partie. */
    void apply(World world);
}
