package com.tilequest.world;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.tilequest.entity.Entity;
import com.tilequest.entity.Hero;

/** La partie en cours : le héros et la carte où il se trouve. */
public class World {

    private final Hero hero;
    private GameMap map;
    private int score;

    /** Crée la partie avec son héros. */
    public World(Hero hero) {
        if (hero == null) {
            throw new IllegalArgumentException("La partie a besoin d'un héros");
        }
        this.hero = hero;
    }

    /** Change de carte et place le héros sur un point d'apparition. */
    public void enterMap(GameMap newMap, String spawnName) {
        Vector2 spawn = newMap.getSpawn(spawnName);
        map = newMap;
        hero.setPosition(spawn.x, spawn.y);
    }

    /** Fait avancer la partie d'une image. */
    public void update(float delta) {
        hero.update(delta, this);
        for (Entity entity : map.getEntities()) {
            entity.update(delta, this);
            if (entity.getBounds().overlaps(hero.getBounds())) {
                entity.onTouchHero(this);
            }
        }
        map.getEntities().removeIf(Entity::isRemoved);
    }

    /** Indique si une zone de la carte courante est bloquée. */
    public boolean isSolid(Rectangle area) {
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
