package com.tilequest.entity;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.tilequest.world.Direction;
import com.tilequest.world.World;

/** Entité qui a des points de vie et qui se déplace : le héros ou un monstre. */
public abstract class Creature extends Entity {

    // Statistiques
    protected int hp;
    protected int maxHp;
    protected float speed;

    // État
    protected Direction facing = Direction.DOWN;
    protected boolean moving;

    /** Crée une créature avec toute sa vie. */
    public Creature(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed) {
        super(type, sprite, x, y, width, height);
        if (maxHp <= 0) {
            throw new IllegalArgumentException("Les points de vie doivent être positifs");
        }
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.speed = speed;
    }

    // Déplacement

    /**
     * Fait avancer la créature d'une image, toujours dans le même ordre.
     * Applique le patron Template Method : les sous-classes choisissent seulement la direction.
     */
    @Override
    public final void update(float delta, World world) {
        Vector2 direction = chooseDirection(delta, world);
        moving = !direction.isZero();
        if (moving) {
            // Même vitesse en diagonale qu'en ligne droite
            direction.nor();
            facing = Direction.fromVector(direction);

            // Un axe après l'autre : contre un mur, la créature glisse au lieu de s'arrêter
            move(direction.x * speed * delta, 0, world);
            move(0, direction.y * speed * delta, world);
        }
        afterMove(delta, world);
    }

    /** Choisit où aller pendant cette image (vecteur nul pour rester sur place). */
    protected abstract Vector2 chooseDirection(float delta, World world);

    /** Appelée à la fin de chaque image, après le déplacement. Ne fait rien par défaut. */
    protected void afterMove(float delta, World world) {
    }

    /** Avance de (dx, dy) pixels, sauf si une tuile solide bloque le passage. */
    protected void move(float dx, float dy, World world) {
        Rectangle next = new Rectangle(bounds.x + dx, bounds.y + dy, bounds.width, bounds.height);
        if (!world.isSolid(next)) {
            bounds.setPosition(next.x, next.y);
        }
    }

    // Vie

    /** Retire des points de vie, sans descendre sous 0. */
    public void damage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Les dégâts ne peuvent pas être négatifs");
        }
        hp = Math.max(0, hp - amount);
    }

    /** Rend des points de vie, sans dépasser le maximum. Sans effet sur une créature morte. */
    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Le soin ne peut pas être négatif");
        }
        if (!isDead()) {
            hp = Math.min(maxHp, hp + amount);
        }
    }

    /** Indique si la créature n'a plus de vie. */
    public boolean isDead() {
        return hp == 0;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public float getSpeed() {
        return speed;
    }

    public Direction getFacing() {
        return facing;
    }

    public boolean isMoving() {
        return moving;
    }
}
