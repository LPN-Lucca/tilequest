package com.tilequest.view;

import com.badlogic.gdx.graphics.Color;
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

    // Barre du dash : son image agrandie 5 fois, avec un bord d'un pixel autour de la recharge
    private static final float BAR_SCALE = 5;
    private static final float BAR_WIDTH = 18 * BAR_SCALE;
    private static final float BAR_HEIGHT = 4 * BAR_SCALE;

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
    private final Texture shurikenTexture = new Texture("sprites/shuriken.png");
    private final TextureRegion shuriken = new TextureRegion(shurikenTexture, 0, 0, FRAME_SIZE, FRAME_SIZE);
    private final Texture barTexture = new Texture("sprites/bar.png");
    private final Texture fillTexture = new Texture("sprites/bar_fill.png");
    private final TextureRegion fill = new TextureRegion(fillTexture, 2, 4, 8, 8);
    private final DialogBox dialogBox = new DialogBox();

    /** Crée l'affichage d'une partie. */
    public Hud(World world) {
        this.world = world;
        // Les lettres agrandies restent nettes
        font.getRegion().getTexture().setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
    }

    /** Dessine la vie, le shuriken et le dash en haut à gauche, le score en haut à droite et le dialogue en bas. */
    public void render() {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawHearts(world.getHero());
        drawShuriken(world.getHero());
        drawDashBar(world.getHero());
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

    /** Dessine le shuriken sous les cœurs, avec sa touche ou le temps qu'il lui reste à se recharger. */
    private void drawShuriken(Hero hero) {
        float y = VIEW_HEIGHT - 2 * (MARGIN + HEART_SIZE);
        batch.draw(shuriken, MARGIN, y, HEART_SIZE, HEART_SIZE);
        font.draw(batch, chooseShurikenText(hero.getThrowWait()), 2 * MARGIN + HEART_SIZE, y + HEART_SIZE * 0.7f);
    }

    /** Dessine sous le shuriken une barre bleue qui se remplit pendant la recharge du dash. */
    private void drawDashBar(Hero hero) {
        float y = VIEW_HEIGHT - 2 * (MARGIN + HEART_SIZE) - MARGIN - BAR_HEIGHT;
        batch.draw(barTexture, MARGIN, y, BAR_WIDTH, BAR_HEIGHT);
        batch.setColor(Color.SKY);
        batch.draw(fill, MARGIN + BAR_SCALE, y + BAR_SCALE,
            (BAR_WIDTH - 2 * BAR_SCALE) * hero.getDashCharge(), BAR_HEIGHT - 2 * BAR_SCALE);
        batch.setColor(Color.WHITE);
        font.draw(batch, "C", 2 * MARGIN + BAR_WIDTH, y + BAR_HEIGHT * 0.8f);
    }

    /** Renvoie le texte à côté du shuriken : sa touche s'il est prêt, sinon les secondes restantes. */
    static String chooseShurikenText(float wait) {
        return wait > 0 ? (int) Math.ceil(wait) + " s" : "F";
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
        shurikenTexture.dispose();
        barTexture.dispose();
        fillTexture.dispose();
        dialogBox.dispose();
    }
}
