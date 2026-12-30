package com.tilequest.view;

import com.badlogic.gdx.graphics.Texture;

import java.util.HashMap;
import java.util.Map;

/** Garde les images déjà chargées, pour ne lire chaque fichier qu'une fois. */
public class SpriteCache {

    private final Map<String, Texture> textures = new HashMap<>();

    /** Renvoie l'image demandée, en la lisant au premier appel. */
    public Texture get(String path) {
        Texture texture = textures.get(path);
        if (texture == null) {
            texture = new Texture(path);
            textures.put(path, texture);
        }
        return texture;
    }

    /** Libère toutes les images. */
    public void dispose() {
        for (Texture texture : textures.values()) {
            texture.dispose();
        }
    }
}
