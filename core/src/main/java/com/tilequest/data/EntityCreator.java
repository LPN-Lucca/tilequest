package com.tilequest.data;

import com.tilequest.entity.Entity;

/** Fonction qui crée une entité à partir de ses valeurs et de sa position. */
public interface EntityCreator {

    /** Crée l'entité, avec son coin bas-gauche en (x, y). */
    Entity create(EntityConfig config, float x, float y);
}
