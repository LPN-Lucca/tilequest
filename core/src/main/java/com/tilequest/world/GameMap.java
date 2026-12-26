package com.tilequest.world;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Une carte du jeu : ses tuiles solides, ses points d'apparition et ses entités. */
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
    private final boolean[][] solid;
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
        this.solid = new boolean[columns][rows];
    }

    // Collisions

    /** Rend une tuile solide (colonne 0 à gauche, ligne 0 en bas). */
    public void setSolid(int column, int row) {
        solid[column][row] = true;
    }

    /** Indique si une zone touche une tuile solide ou sort de la carte. */
    public boolean isSolid(Rectangle area) {
        // On ne peut pas sortir de la carte
        if (area.x < 0 || area.y < 0 || area.x + area.width > getWidth() || area.y + area.height > getHeight()) {
            return true;
        }

        // Tuiles recouvertes par la zone
        int firstColumn = (int) (area.x / tileSize);
        int firstRow = (int) (area.y / tileSize);
        for (int column = firstColumn; column * tileSize < area.x + area.width; column++) {
            for (int row = firstRow; row * tileSize < area.y + area.height; row++) {
                if (solid[column][row]) {
                    return true;
                }
            }
        }
        return false;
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
