package com.tilequest.view;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.tilequest.entity.Creature;
import com.tilequest.entity.Entity;
import com.tilequest.entity.Hero;
import com.tilequest.entity.Monster;
import com.tilequest.entity.Npc;
import com.tilequest.entity.Projectile;
import com.tilequest.world.Direction;

import java.util.List;

/** Dessine les entités : marche, coup du héros et clignotement quand il est blessé. */
public class EntityRenderer {

    // Taille d'une image dans les planches de sprites
    private static final int FRAME_SIZE = 16;

    // Animation de marche : 4 images, l'une sous l'autre
    private static final int WALK_FRAMES = 4;
    private static final float FRAME_DURATION = 0.15f;

    // Ligne de l'image où le héros frappe
    private static final int ATTACK_ROW = 4;

    // Rotation du shuriken : 2 images, l'une à côté de l'autre
    private static final int SPIN_FRAMES = 2;
    private static final float SPIN_DURATION = 0.05f;

    // Durée entre deux clignotements du héros blessé, en secondes
    private static final float BLINK_DURATION = 0.1f;

    // Bulle au-dessus des personnages à qui on peut parler
    private static final String BUBBLE_SPRITE = "sprites/talk.png";

    private final SpriteCache sprites = new SpriteCache();
    private final AttackRenderer attackRenderer = new AttackRenderer();

    // Temps écoulé depuis le début, en secondes
    private float time;

    /** Fait avancer les animations. */
    public void update(float delta) {
        time += delta;
    }

    /** Dessine l'entité, et la bulle des personnages à qui on peut parler. */
    public void draw(SpriteBatch batch, Entity entity) {
        if (entity.getSprite() == null) {
            return;
        }
        if (entity instanceof Hero) {
            drawHero(batch, (Hero) entity);
            return;
        }

        // Un objet ou un personnage immobile garde la première image
        int column = 0;
        int row = 0;
        if (entity instanceof Creature) {
            Creature creature = (Creature) entity;
            column = chooseColumn(creature.getFacing());
            row = chooseRow(creature.isMoving(), time);
        }

        if (entity instanceof Projectile) {
            column = (int) (time / SPIN_DURATION) % SPIN_FRAMES;
        }

        drawFrame(batch, entity, column, row);

        if (hasBubble(entity)) {
            Rectangle bounds = entity.getBounds();
            Texture bubble = sprites.get(BUBBLE_SPRITE);
            batch.draw(bubble, bounds.x + (bounds.width - bubble.getWidth()) / 2, bounds.y + FRAME_SIZE);
        }
    }

    /** Dessine le héros et son sabre. */
    private void drawHero(SpriteBatch batch, Hero hero) {
        // Il est aussi intouchable pendant un dash, mais il ne clignote que s'il est blessé
        if (isHidden(hero.isInvincible() && !hero.isDashing(), time)) {
            return;
        }
        int column = chooseColumn(hero.getFacing());
        int row = hero.isAttacking() ? ATTACK_ROW : chooseRow(hero.isMoving(), time);

        // Vu de dos, le sabre est caché derrière le héros
        if (hero.getFacing() == Direction.UP) {
            attackRenderer.drawSword(batch, hero);
            drawFrame(batch, hero, column, row);
        } else {
            drawFrame(batch, hero, column, row);
            attackRenderer.drawSword(batch, hero);
        }
    }

    /** Dessine une case de la planche, centrée sur la largeur de l'entité et posée en bas. */
    private void drawFrame(SpriteBatch batch, Entity entity, int column, int row) {
        Rectangle bounds = entity.getBounds();
        float x = bounds.x + (bounds.width - FRAME_SIZE) / 2;
        batch.draw(sprites.get(entity.getSprite()), x, bounds.y,
            column * FRAME_SIZE, row * FRAME_SIZE, FRAME_SIZE, FRAME_SIZE);
    }

    /** Dessine les coups reçus par le héros et par les monstres, à appeler en dernier pour les voir par-dessus. */
    public void drawHits(SpriteBatch batch, List<Entity> entities, Hero hero) {
        for (Entity entity : entities) {
            if (entity instanceof Monster) {
                attackRenderer.drawHit(batch, (Monster) entity, hero);
                attackRenderer.drawImpact(batch, (Monster) entity);
            }
        }
    }

    /** Indique si l'entité a une bulle : un personnage qui n'est pas déjà en train de parler. */
    static boolean hasBubble(Entity entity) {
        return entity instanceof Npc && !((Npc) entity).isTalking();
    }

    /** Renvoie la colonne de la planche pour une direction : bas, haut, gauche, droite. */
    static int chooseColumn(Direction facing) {
        switch (facing) {
            case UP:
                return 1;
            case LEFT:
                return 2;
            case RIGHT:
                return 3;
            default:
                return 0;
        }
    }

    /** Renvoie la ligne de la planche : la première à l'arrêt, sinon elle change avec le temps. */
    static int chooseRow(boolean moving, float time) {
        return moving ? (int) (time / FRAME_DURATION) % WALK_FRAMES : 0;
    }

    /** Indique si le héros est caché pour clignoter : une fois sur deux tant qu'il est blessé. */
    static boolean isHidden(boolean hurt, float time) {
        return hurt && (int) (time / BLINK_DURATION) % 2 == 1;
    }

    /** Libère les images. */
    public void dispose() {
        sprites.dispose();
        attackRenderer.dispose();
    }
}
