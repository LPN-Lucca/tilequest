package com.tilequest.data;

import java.util.HashMap;
import java.util.Map;

/** Les valeurs d'un type d'entité, lues dans entities.json. */
public class EntityConfig {

    private final String type;
    private final Map<String, String> values;

    /** Crée la configuration d'un type, avec ses valeurs sous forme de texte. */
    public EntityConfig(String type, Map<String, String> values) {
        this.type = type;
        this.values = values;
    }

    /** Renvoie les mêmes valeurs, remplacées ou complétées par celles données. */
    public EntityConfig with(Map<String, String> newValues) {
        Map<String, String> merged = new HashMap<>(values);
        merged.putAll(newValues);
        return new EntityConfig(type, merged);
    }

    public String getType() {
        return type;
    }

    /** Renvoie une valeur obligatoire. */
    public String getString(String key) {
        String value = values.get(key);
        if (value == null) {
            throw new ContentException("Il manque la valeur \"" + key + "\" pour le type " + type);
        }
        return value;
    }

    /** Renvoie une valeur facultative, ou la valeur par défaut si elle est absente. */
    public String getString(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }

    /** Renvoie une valeur obligatoire sous forme de nombre entier. */
    public int getInt(String key) {
        try {
            return Integer.parseInt(getString(key));
        } catch (NumberFormatException e) {
            throw new ContentException("La valeur \"" + key + "\" du type " + type + " doit être un nombre entier", e);
        }
    }

    /** Renvoie une valeur obligatoire sous forme de nombre à virgule. */
    public float getFloat(String key) {
        try {
            return Float.parseFloat(getString(key));
        } catch (NumberFormatException e) {
            throw new ContentException("La valeur \"" + key + "\" du type " + type + " doit être un nombre", e);
        }
    }
}
