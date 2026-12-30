package com.tilequest.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.tilequest.entity.Hero;
import com.tilequest.world.Direction;

/** Lit le clavier à chaque image et transmet les demandes au héros. */
public class InputController {

    private final Hero hero;

    /** Crée le contrôleur du héros. */
    public InputController(Hero hero) {
        if (hero == null) {
            throw new IllegalArgumentException("Le contrôleur a besoin d'un héros");
        }
        this.hero = hero;
    }

    /** Envoie au héros les directions des touches enfoncées, et les touches pour parler, attaquer et foncer. */
    public void update() {
        // Flèches, ou ZQSD : LibGDX nomme les touches comme sur un clavier QWERTY (W = Z, A = Q)
        if (isPressed(Keys.UP, Keys.W)) {
            hero.addDirection(Direction.UP);
        }
        if (isPressed(Keys.DOWN, Keys.S)) {
            hero.addDirection(Direction.DOWN);
        }
        if (isPressed(Keys.LEFT, Keys.A)) {
            hero.addDirection(Direction.LEFT);
        }
        if (isPressed(Keys.RIGHT, Keys.D)) {
            hero.addDirection(Direction.RIGHT);
        }

        // E pour parler : un seul appui = une seule réplique
        hero.setInteracting(Gdx.input.isKeyJustPressed(Keys.E));

        // Espace pour frapper : un seul appui = un seul coup
        if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            hero.attack();
        }

        // F pour lancer un shuriken, s'il est rechargé
        if (Gdx.input.isKeyJustPressed(Keys.F)) {
            hero.throwShuriken();
        }

        // C pour foncer et éviter un coup
        if (Gdx.input.isKeyJustPressed(Keys.C)) {
            hero.dash();
        }
    }

    /** Indique si l'une des deux touches est enfoncée. */
    private boolean isPressed(int key, int otherKey) {
        return Gdx.input.isKeyPressed(key) || Gdx.input.isKeyPressed(otherKey);
    }
}
