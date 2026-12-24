package com.tilequest.entity;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.world.World;

import java.util.List;

/** Un personnage non joueur : il dit ses répliques quand le héros lui parle. */
public class Npc extends Entity {

    // Numéro de la réplique quand personne ne parle au personnage
    private static final int SILENT = -1;

    private final List<String> lines;

    // Distance à laquelle le héros peut lui parler, en pixels
    private final float talkRange;

    // État
    private int currentLine = SILENT;

    /** Crée un personnage avec ses répliques. */
    public Npc(String type, String sprite, float x, float y, float width, float height, List<String> lines,
               float talkRange) {
        super(type, sprite, x, y, width, height);
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Un personnage a besoin d'au moins une réplique");
        }
        this.lines = lines;
        this.talkRange = talkRange;
    }

    /** Passe à la réplique suivante si le héros lui parle, et se tait s'il s'éloigne. */
    @Override
    public void update(float delta, World world) {
        Hero hero = world.getHero();
        if (!isNear(hero)) {
            currentLine = SILENT;
        } else if (hero.isInteracting()) {
            nextLine();
        }
    }

    /** Passe à la réplique suivante, ou termine la conversation après la dernière. */
    private void nextLine() {
        currentLine++;
        if (currentLine == lines.size()) {
            currentLine = SILENT;
        }
    }

    /** Indique si le héros est assez près pour parler. */
    private boolean isNear(Hero hero) {
        Vector2 center = bounds.getCenter(new Vector2());
        Vector2 heroCenter = hero.getBounds().getCenter(new Vector2());
        return center.sub(heroCenter).len() <= talkRange;
    }

    /** Indique si une réplique est à afficher. */
    public boolean isTalking() {
        return currentLine != SILENT;
    }

    /** Renvoie la réplique à afficher, ou null si le personnage ne parle pas. */
    public String getCurrentLine() {
        return isTalking() ? lines.get(currentLine) : null;
    }
}
