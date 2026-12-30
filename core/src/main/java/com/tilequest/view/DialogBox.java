package com.tilequest.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.tilequest.entity.Entity;
import com.tilequest.entity.Npc;

import java.util.List;

/** La boîte en bas de l'écran où s'affichent les répliques des personnages. */
public class DialogBox {

    // Place de la boîte et du texte, en pixels de l'affichage
    private static final float X = 20;
    private static final float Y = 8;
    private static final float WIDTH = 600;
    private static final float HEIGHT = 114;
    private static final float PADDING = 28;

    private final Texture box = new Texture("sprites/dialog.png");
    private final BitmapFont font = new BitmapFont();

    /** Crée la boîte, avec un texte foncé sur le fond clair. */
    public DialogBox() {
        font.setColor(Color.BLACK);
    }

    /** Dessine la réplique du personnage qui parle, ou rien si personne ne parle. */
    public void draw(SpriteBatch batch, List<Entity> entities) {
        String line = findLine(entities);
        if (line == null) {
            return;
        }
        float textWidth = WIDTH - 2 * PADDING;
        batch.draw(box, X, Y, WIDTH, HEIGHT);
        // Un texte trop long passe à la ligne
        font.draw(batch, line, X + PADDING, Y + HEIGHT - PADDING, textWidth, Align.left, true);
        font.draw(batch, "E : suite", X + PADDING, Y + PADDING, textWidth, Align.right, false);
    }

    /** Cherche la réplique à afficher, ou null si personne ne parle. */
    static String findLine(List<Entity> entities) {
        for (Entity entity : entities) {
            if (entity instanceof Npc && ((Npc) entity).isTalking()) {
                return ((Npc) entity).getCurrentLine();
            }
        }
        return null;
    }

    /** Libère l'image et la police. */
    public void dispose() {
        box.dispose();
        font.dispose();
    }
}
