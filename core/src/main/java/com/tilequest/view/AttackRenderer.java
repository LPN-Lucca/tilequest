package com.tilequest.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.tilequest.entity.Hero;
import com.tilequest.entity.Monster;
import com.tilequest.world.Direction;

/** Dessine les coups : le sabre du héros et les coups des monstres. */
public class AttackRenderer {

    // Traînée, croix et éclat : 4 images carrées, côte à côte
    private static final int SLASH_SIZE = 32;
    private static final int SLASH_FRAMES = 4;

    // Distance entre le centre du héros et celui du sabre ou de la traînée, en pixels
    private static final float SWORD_DISTANCE = 9;
    private static final float SLASH_DISTANCE = 5;

    // Durée de l'image du coup d'un monstre, en secondes
    private static final float HIT_DURATION = 0.4f;

    // Durée de l'éclat sur un monstre blessé, en secondes
    private static final float IMPACT_DURATION = 0.3f;

    // Place du sabre quand le héros ne frappe pas
    private static final float REST_X = 6;
    private static final float REST_Y = -2;

    private final Texture sword = new Texture("sprites/sword.png");
    private final Texture slash = new Texture("sprites/slash.png");
    private final Texture hit = new Texture("sprites/hit.png");
    private final Texture impact = new Texture("sprites/impact.png");

    /** Dessine le sabre à côté du héros, ou devant lui avec la traînée quand il frappe. */
    public void drawSword(SpriteBatch batch, Hero hero) {
        Rectangle bounds = hero.getBounds();
        float x = bounds.x + bounds.width / 2;
        float y = bounds.y + bounds.height / 2;
        Direction facing = hero.getFacing();

        if (!hero.isAttacking()) {
            float side = facing == Direction.LEFT ? -REST_X : REST_X;
            drawCentered(batch, sword, 0, sword.getWidth(), x + side, y + REST_Y, 0);
            return;
        }

        // Sur son image, le sabre pointe vers le bas : un quart de tour le met vers la droite
        drawCentered(batch, sword, 0, sword.getWidth(),
            x + facing.getDx() * SWORD_DISTANCE, y + facing.getDy() * SWORD_DISTANCE, chooseAngle(facing) + 90);
        drawCentered(batch, slash, chooseFrame(hero.getAttackProgress()) * SLASH_SIZE, SLASH_SIZE,
            x + facing.getDx() * SLASH_DISTANCE, y + facing.getDy() * SLASH_DISTANCE, chooseAngle(facing));
    }

    /** Dessine une croix rouge sur le héros si le monstre vient de le blesser. */
    public void drawHit(SpriteBatch batch, Monster monster, Hero hero) {
        float progress = monster.getTimeSinceHit() / HIT_DURATION;
        if (progress < 1) {
            Rectangle bounds = hero.getBounds();
            batch.setColor(Color.RED);
            drawCentered(batch, hit, chooseFrame(progress) * SLASH_SIZE, SLASH_SIZE,
                bounds.x + bounds.width / 2, bounds.y + bounds.height / 2, 0);
            batch.setColor(Color.WHITE);
        }
    }

    /** Dessine un éclat sur le monstre si le héros vient de le blesser. */
    public void drawImpact(SpriteBatch batch, Monster monster) {
        float progress = monster.getTimeSinceHurt() / IMPACT_DURATION;
        if (progress < 1) {
            Rectangle bounds = monster.getBounds();
            drawCentered(batch, impact, chooseFrame(progress) * SLASH_SIZE, SLASH_SIZE,
                bounds.x + bounds.width / 2, bounds.y + bounds.height / 2, 0);
        }
    }

    /** Dessine une image de la planche, tournée autour de son centre (x, y). */
    private void drawCentered(SpriteBatch batch, Texture sheet, int frameX, int width, float x, float y, float angle) {
        int height = sheet.getHeight();
        batch.draw(sheet, x - width / 2f, y - height / 2f, width / 2f, height / 2f, width, height,
            1, 1, angle, frameX, 0, width, height, false, false);
    }

    /** Renvoie l'angle d'une direction en degrés, à partir de la droite. */
    static float chooseAngle(Direction facing) {
        switch (facing) {
            case UP:
                return 90;
            case LEFT:
                return 180;
            case DOWN:
                return 270;
            default:
                return 0;
        }
    }

    /** Renvoie le numéro de l'image à dessiner, selon l'avancement du coup (de 0 à 1). */
    static int chooseFrame(float progress) {
        return Math.min(SLASH_FRAMES - 1, (int) (progress * SLASH_FRAMES));
    }

    /** Libère les images. */
    public void dispose() {
        sword.dispose();
        slash.dispose();
        hit.dispose();
        impact.dispose();
    }
}
