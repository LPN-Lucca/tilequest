package com.tilequest.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Écran avec du texte centré, qui attend la touche Entrée.
 * Applique le patron Template Method : les sous-classes choisissent seulement le texte.
 */
public abstract class MenuScreen extends ScreenAdapter {

    // Taille de l'écran, en pixels du menu (la fenêtre est agrandie)
    private static final float VIEW_WIDTH = 640;
    private static final float VIEW_HEIGHT = 360;

    // Ce qu'il faut faire quand le joueur appuie sur Entrée
    private final Runnable onEnter;

    // Affichage
    private final FitViewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT);
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();

    /** Crée l'écran avec l'action de la touche Entrée. */
    public MenuScreen(Runnable onEnter) {
        if (onEnter == null) {
            throw new IllegalArgumentException("Le menu a besoin d'une action");
        }
        this.onEnter = onEnter;
        // Les lettres agrandies restent nettes
        font.getRegion().getTexture().setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawTexts();
        batch.end();

        // En dernier, car l'action peut fermer cet écran
        if (Gdx.input.isKeyJustPressed(Keys.ENTER)) {
            onEnter.run();
        }
    }

    /** Écrit les textes de l'écran. */
    protected abstract void drawTexts();

    /** Écrit un texte centré sur la largeur, à la hauteur y. */
    protected void drawCentered(String text, float y, int scale) {
        font.getData().setScale(scale);
        font.draw(batch, text, 0, y, VIEW_WIDTH, Align.center, false);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
