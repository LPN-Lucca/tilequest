package com.tilequest.world;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Une carte du jeu : sa taille, ses points d'apparition et les entités qui s'y trouvent. */
public class GameMap {

    // Informations
    private final String id;
    private final String name;
    private final String music;

    // Taille
    private final int columns;
    private final int rows;
    private final int tileSize;

    // Contenu
    private final Map<String, Vector2> spawns = new HashMap<>();
    private final List<Entity> entities = new ArrayList<>();

    /** Crée une carte vide de columns x rows tuiles. */
    public GameMap(String id, String name, String music, int columns, int rows, int tileSize) {
        this.id = id;
        this.name = name;
        this.music = music;
        this.columns = columns;
        this.rows = rows;
        this.tileSize = tileSize;
    }

    // Points d'apparition

    /** Ajoute un point où le héros peut apparaître. */
    public void addSpawn(String spawnName, float x, float y) {
        spawns.put(spawnName, new Vector2(x, y));
    }

    /** Renvoie la position d'un point d'apparition. */
    public Vector2 getSpawn(String spawnName) {
        Vector2 spawn = spawns.get(spawnName);
        if (spawn == null) {
            throw new IllegalArgumentException("La carte " + id + " n'a pas de point d'apparition " + spawnName);
        }
        return spawn;
    }

    // Entités

    /** Ajoute une entité sur la carte. */
    public void addEntity(Entity entity) {
        entities.add(entity);
    }

    public List<Entity> getEntities() {
        return entities;
    }

    // Accesseurs

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMusic() {
        return music;
    }

    public int getTileSize() {
        return tileSize;
    }

    /** Largeur de la carte en pixels. */
    public float getWidth() {
        return columns * tileSize;
    }

    /** Hauteur de la carte en pixels. */
    public float getHeight() {
        return rows * tileSize;
    }
}
