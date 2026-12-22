package com.tilequest.data;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.util.Map;

/** Tous les types d'entités du jeu, lus dans entities.json avec Gson. */
public class EntityCatalog {

    // Pour chaque type ("hero", "slime"...), ses valeurs par nom
    private final Map<String, Map<String, String>> types;

    /** Lit le catalogue à partir du texte du fichier JSON. */
    public EntityCatalog(String json) {
        try {
            types = new Gson().fromJson(json, new TypeToken<Map<String, Map<String, String>>>() { });
        } catch (JsonParseException e) {
            throw new ContentException("Le fichier entities.json est mal écrit : " + e.getMessage(), e);
        }
    }

    /** Renvoie les valeurs d'un type d'entité. */
    public EntityConfig get(String type) {
        Map<String, String> values = types.get(type);
        if (values == null) {
            throw new ContentException("Le type " + type + " n'existe pas dans entities.json");
        }
        return new EntityConfig(type, values);
    }
}
