package com.tilequest.entity;

import com.badlogic.gdx.math.Rectangle;
import com.tilequest.world.World;

/** Tout ce qui se trouve sur une carte : héros, monstres, objets, personnages, portails. */
public abstract class Entity {

    // Identité
    protected final String type;
    protected final String sprite;

    // Position
    protected final Rectangle bounds;

    // État
    protected boolean removed;

    /** Crée une entité à la position (x, y), coin bas-gauche, en pixels. */
    public Entity(String type, String sprite, float x, float y, float width, float height) {
        if (type == null) {
            throw new IllegalArgumentException("Une entité doit avoir un type");
        }
        this.type = type;
        this.sprite = sprite;
        this.bounds = new Rectangle(x, y, width, height);
    }

    /** Fait avancer l'entité d'une image. Ne fait rien par défaut. */
    public void update(float delta, World world) {
    }

    /** Réagit quand le héros touche l'entité. Ne fait rien par défaut. */
    public void onTouchHero(World world) {
    }

    /** Réagit quand le héros frappe l'entité. Ne fait rien par défaut. */
    public void onAttacked(int amount, World world) {
    }

    /** Indique si l'entité bloque le passage. Non par défaut. */
    public boolean isSolid() {
        return false;
    }

    /** Place le coin bas-gauche de l'entité en (x, y). */
    public void setPosition(float x, float y) {
        bounds.setPosition(x, y);
    }

    /** Retire l'entité de la carte à la fin de l'image. */
    public void remove() {
        removed = true;
    }

    public String getType() {
        return type;
    }

    public String getSprite() {
        return sprite;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public boolean isRemoved() {
        return removed;
    }
}
