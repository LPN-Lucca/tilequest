package com.tilequest.view;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.tilequest.entity.Hero;
import com.tilequest.world.World;

/** Affiche la vie du héros, le score et les dialogues par-dessus la carte. */
public class Hud {

    // Taille de l'affichage, en pixels (la fenêtre est agrandie)
    private static final float VIEW_WIDTH = 640;
    private static final float VIEW_HEIGHT = 360;
    private static final float MARGIN = 8;

    // Taille d'un cœur dans l'image, puis à l'écran
    private static final int FRAME_SIZE = 16;
    private static final float HEART_SIZE = 32;

    // Points de vie représentés par un cœur
    private static final int HP_PER_HEART = 2;

    // Place de chaque cœur dans l'image (elle contient aussi des quarts, pas utilisés)
    static final int EMPTY = 0;
    static final int HALF = 2;
    static final int FULL = 4;

    // Modèle
    private final World world;

    // Affichage
    private final FitViewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT);
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private final Texture heartTexture = new Texture("sprites/hearts.png");
    private final TextureRegion[] hearts = TextureRegion.split(heartTexture, FRAME_SIZE, FRAME_SIZE)[0];
    private final DialogBox dialogBox = new DialogBox();

    /** Crée l'affichage d'une partie. */
    public Hud(World world) {
        this.world = world;
        // Les lettres agrandies restent nettes
        font.getRegion().getTexture().setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
    }

    /** Dessine les cœurs en haut à gauche, le score en haut à droite et le dialogue en bas. */
    public void render() {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawHearts(world.getHero());
        font.draw(batch, "Score : " + world.getScore(), MARGIN, VIEW_HEIGHT - 2 * MARGIN,
            VIEW_WIDTH - 2 * MARGIN, Align.right, false);
        dialogBox.draw(batch, world.getMap().getEntities());
        batch.end();
    }

    /** Dessine les cœurs du héros, de gauche à droite. */
    private void drawHearts(Hero hero) {
        float y = VIEW_HEIGHT - MARGIN - HEART_SIZE;
        for (int i = 0; i < countHearts(hero.getMaxHp()); i++) {
            TextureRegion heart = hearts[chooseHeart(hero.getHp(), i)];
            batch.draw(heart, MARGIN + i * HEART_SIZE, y, HEART_SIZE, HEART_SIZE);
        }
    }

    /** Renvoie le nombre de cœurs à afficher (un nombre impair est arrondi au-dessus). */
    static int countHearts(int maxHp) {
        return (maxHp + 1) / HP_PER_HEART;
    }

    /** Choisit l'image du cœur numéro index : plein, à moitié ou vide. */
    static int chooseHeart(int hp, int index) {
        // Vie qui reste pour ce cœur, une fois les précédents remplis
        int remaining = hp - index * HP_PER_HEART;
        if (remaining >= HP_PER_HEART) {
            return FULL;
        }
        return remaining > 0 ? HALF : EMPTY;
    }

    /** Adapte l'affichage à la taille de la fenêtre. */
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /** Libère les images et la police. */
    public void dispose() {
        batch.dispose();
        font.dispose();
        heartTexture.dispose();
        dialogBox.dispose();
    }
}
