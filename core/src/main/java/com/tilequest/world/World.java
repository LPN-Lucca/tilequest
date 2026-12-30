package com.tilequest.world;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Entity;
import com.tilequest.entity.Hero;

import java.util.ArrayList;
import java.util.List;

/** La partie en cours : le héros et la carte où il se trouve. */
public class World {

    private final Hero hero;
    private GameMap map;
    private int score;
    private GameStatus status = GameStatus.PLAYING;

    // Voyage demandé par un portail, ou null
    private String nextMapId;
    private String nextSpawn;

    // Ceux qui sont prévenus des événements (patron Observer)
    private final List<GameListener> listeners = new ArrayList<>();

    /** Crée la partie avec son héros. */
    public World(Hero hero) {
        if (hero == null) {
            throw new IllegalArgumentException("La partie a besoin d'un héros");
        }
        this.hero = hero;
    }

    /** Ajoute quelqu'un à prévenir des événements de la partie. */
    public void addListener(GameListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Le listener ne peut pas être nul");
        }
        listeners.add(listener);
    }

    /** Change de carte et place le héros sur un point d'apparition. */
    public void enterMap(GameMap newMap, String spawnName) {
        Vector2 spawn = newMap.getSpawn(spawnName);
        map = newMap;
        hero.setPosition(spawn.x, spawn.y);
        nextMapId = null;
        nextSpawn = null;
        for (GameListener listener : listeners) {
            listener.onMapChanged(map);
        }
    }

    /** Demande un changement de carte : TileQuestGame charge la carte à la fin de l'image. */
    public void requestTravel(String mapId, String spawnName) {
        nextMapId = mapId;
        nextSpawn = spawnName;
    }

    /** Renvoie la carte demandée par un portail, ou null s'il n'y en a pas. */
    public String getNextMapId() {
        return nextMapId;
    }

    public String getNextSpawn() {
        return nextSpawn;
    }

    /** Fait avancer la partie d'une image, sauf si elle est finie. */
    public void update(float delta) {
        if (status != GameStatus.PLAYING) {
            return;
        }
        int hpBefore = hero.getHp();
        hero.update(delta, this);
        updateEntities(delta);

        // Les dégâts reçus pendant l'image
        if (hero.getHp() < hpBefore) {
            for (GameListener listener : listeners) {
                listener.onHeroHurt();
            }
        }
        if (hero.isDead()) {
            endGame(GameStatus.LOST);
        }
    }

    /** Fait avancer les entités de la carte et retire celles qui ont disparu. */
    private void updateEntities(float delta) {
        for (Entity entity : map.getEntities()) {
            entity.update(delta, this);
            if (entity.getBounds().overlaps(hero.getBounds())) {
                entity.onTouchHero(this);
            }
        }
        map.getEntities().removeIf(Entity::isRemoved);
    }

    /** Gagne la partie. */
    public void win() {
        endGame(GameStatus.WON);
    }

    /** Termine la partie, une seule fois. */
    private void endGame(GameStatus result) {
        if (status != GameStatus.PLAYING) {
            return;
        }
        status = result;
        for (GameListener listener : listeners) {
            listener.onGameEnded(status);
        }
    }

    public GameStatus getStatus() {
        return status;
    }

    /** Indique si une zone de la carte courante est bloquée, par une tuile ou par une entité solide. */
    public boolean isSolid(Rectangle area) {
        for (Entity entity : map.getEntities()) {
            if (entity.isSolid() && entity.getBounds().overlaps(area)) {
                return true;
            }
        }
        return map.isSolid(area);
    }

    /** Ajoute des points au score de la partie. */
    public void addScore(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Les points ne peuvent pas être négatifs");
        }
        score += points;
    }

    public int getScore() {
        return score;
    }

    public Hero getHero() {
        return hero;
    }

    public GameMap getMap() {
        return map;
    }
}
