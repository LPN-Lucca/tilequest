package com.tilequest.entity;

import com.tilequest.item.ItemEffect;
import com.tilequest.world.World;

/** Un objet posé sur la carte : son effet est donné par un ItemEffect (patron Strategy). */
public class Item extends Entity {

    private final ItemEffect effect;

    /** Crée un objet avec son effet. */
    public Item(String type, String sprite, float x, float y, float width, float height, ItemEffect effect) {
        super(type, sprite, x, y, width, height);
        if (effect == null) {
            throw new IllegalArgumentException("Un objet a besoin d'un effet");
        }
        this.effect = effect;
    }

    /** Applique l'effet, puis l'objet disparaît de la carte. */
    @Override
    public void onTouchHero(World world) {
        if (!effect.canApply(world)) {
            return;
        }
        effect.apply(world);
        remove();
    }
}
