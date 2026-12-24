package com.tilequest;

import com.tilequest.data.EntityConfig;
import com.tilequest.data.EntityFactory;
import com.tilequest.entity.Hero;

/** Enregistre dans la factory toutes les sortes d'entités du jeu. */
public class GameContent {

    /** Associe chaque kind de entities.json à la fonction qui le crée : une ligne par kind. */
    public static void registerAll(EntityFactory factory) {
        factory.register("hero", GameContent::createHero);
    }

    /** Crée le héros avec ses valeurs. */
    private static Hero createHero(EntityConfig config, float x, float y) {
        return new Hero(config.getType(), config.getString("sprite"), x, y,
            config.getFloat("width"), config.getFloat("height"),
            config.getInt("hp"), config.getFloat("speed"));
    }
}
