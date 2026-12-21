package com.tilequest.entity;

/** Le personnage joué au clavier. */
public class Hero extends Creature {

    /** Crée le héros. */
    public Hero(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed) {
        super(type, sprite, x, y, width, height, maxHp, speed);
    }
}
