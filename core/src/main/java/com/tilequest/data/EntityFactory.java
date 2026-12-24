package com.tilequest.data;

import com.tilequest.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Crée les entités du jeu à partir de leur type dans entities.json.
 * Applique le patron Factory : elle ne connaît aucune classe concrète, GameContent les enregistre.
 */
public class EntityFactory {

    private final EntityCatalog catalog;

    // Pour chaque kind ("hero", "monster"...), la fonction qui crée l'entité
    private final Map<String, EntityCreator> creators = new HashMap<>();

    /** Crée une factory vide, qui lit les valeurs dans le catalogue. */
    public EntityFactory(EntityCatalog catalog) {
        this.catalog = catalog;
    }

    /** Enregistre la fonction qui crée les entités d'un kind. */
    public void register(String kind, EntityCreator creator) {
        creators.put(kind, creator);
    }

    /** Crée une entité d'un type : les propriétés données remplacent les valeurs du JSON. */
    public Entity create(String type, float x, float y, Map<String, String> properties) {
        EntityConfig config = catalog.get(type).with(properties);
        String kind = config.getString("kind");
        EntityCreator creator = creators.get(kind);
        if (creator == null) {
            throw new ContentException("Le kind " + kind + " du type " + type + " n'est pas enregistré dans GameContent");
        }
        return creator.create(config, x, y);
    }
}
