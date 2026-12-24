package com.tilequest.data;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.tilequest.world.GameMap;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Charge les cartes Tiled du dossier assets/maps. C'est la seule classe qui lit Tiled. */
public class MapLoader {

    private final TmxMapLoader tmxLoader = new TmxMapLoader();
    private final EntityFactory factory;

    // Cartes déjà chargées, pour ne lire chaque fichier qu'une fois
    private final Map<String, TiledMap> tiledMaps = new HashMap<>();
    private final Map<String, GameMap> maps = new HashMap<>();

    /** Crée le chargeur, avec la factory qui crée les entités des cartes. */
    public MapLoader(EntityFactory factory) {
        this.factory = factory;
    }

    /** Renvoie la carte demandée, en la lisant au premier appel (fichier maps/id.tmx). */
    public GameMap load(String mapId) {
        GameMap map = maps.get(mapId);
        if (map == null) {
            TiledMap tiledMap = tmxLoader.load("maps/" + mapId + ".tmx");
            tiledMaps.put(mapId, tiledMap);
            map = buildMap(mapId, tiledMap);
            maps.put(mapId, map);
        }
        return map;
    }

    /** Renvoie la carte Tiled déjà chargée, pour que la vue la dessine. */
    public TiledMap getTiledMap(String mapId) {
        return tiledMaps.get(mapId);
    }

    /** Construit la carte du jeu à partir de la carte Tiled. */
    private GameMap buildMap(String mapId, TiledMap tiledMap) {
        MapProperties properties = tiledMap.getProperties();
        int columns = properties.get("width", Integer.class);
        int rows = properties.get("height", Integer.class);
        int tileSize = properties.get("tilewidth", Integer.class);
        String name = properties.get("name", mapId, String.class);
        String music = properties.get("music", null, String.class);

        GameMap map = new GameMap(mapId, name, music, columns, rows, tileSize);
        readSolidTiles(tiledMap, map);
        readSpawns(tiledMap, map);
        readEntities(tiledMap, map);
        return map;
    }

    /** Lit les tuiles qui ont la propriété solid = true, dans tous les calques de tuiles. */
    private void readSolidTiles(TiledMap tiledMap, GameMap map) {
        for (TiledMapTileLayer layer : tiledMap.getLayers().getByType(TiledMapTileLayer.class)) {
            for (int column = 0; column < layer.getWidth(); column++) {
                for (int row = 0; row < layer.getHeight(); row++) {
                    // Une case vide n'a pas de cellule
                    TiledMapTileLayer.Cell cell = layer.getCell(column, row);
                    if (cell != null && cell.getTile().getProperties().get("solid", false, Boolean.class)) {
                        map.setSolid(column, row);
                    }
                }
            }
        }
    }

    /** Lit les points d'apparition du calque "spawns". */
    private void readSpawns(TiledMap tiledMap, GameMap map) {
        MapLayer layer = tiledMap.getLayers().get("spawns");
        if (layer == null) {
            throw new IllegalArgumentException("La carte " + map.getId() + " n'a pas de calque spawns");
        }
        for (MapObject object : layer.getObjects()) {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            map.addSpawn(object.getName(), x, y);
        }
    }

    /** Crée les entités du calque "entities" : la Class de chaque objet est un type de entities.json. */
    private void readEntities(TiledMap tiledMap, GameMap map) {
        MapLayer layer = tiledMap.getLayers().get("entities");
        if (layer == null) {
            throw new ContentException("La carte " + map.getId() + " n'a pas de calque entities");
        }
        for (MapObject object : layer.getObjects()) {
            MapProperties properties = object.getProperties();
            // LibGDX range la Class de l'objet dans la propriété "type"
            String type = properties.get("type", String.class);
            if (type == null) {
                throw new ContentException("Carte " + map.getId() + " : l'objet n° " + properties.get("id")
                    + " du calque entities n'a pas de Class");
            }
            float x = properties.get("x", Float.class);
            float y = properties.get("y", Float.class);
            map.addEntity(factory.create(type, x, y, toText(properties)));
        }
    }

    /** Convertit en texte les propriétés d'un objet Tiled, comme les valeurs du JSON. */
    private Map<String, String> toText(MapProperties properties) {
        Map<String, String> values = new HashMap<>();
        Iterator<String> keys = properties.getKeys();
        while (keys.hasNext()) {
            String key = keys.next();
            values.put(key, String.valueOf(properties.get(key)));
        }
        // Un point n'a pas de taille dans Tiled : on garde celle du JSON
        if (properties.get("width", Float.class) == 0) {
            values.remove("width");
            values.remove("height");
        }
        return values;
    }

    /** Libère les images de toutes les cartes chargées. */
    public void dispose() {
        for (TiledMap tiledMap : tiledMaps.values()) {
            tiledMap.dispose();
        }
    }
}
