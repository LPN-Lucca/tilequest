package com.tilequest.entity;

/** Entité qui a des points de vie et une vitesse : le héros ou un monstre. */
public abstract class Creature extends Entity {

    // Statistiques
    protected int hp;
    protected int maxHp;
    protected float speed;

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

    // Vie

    /** Retire des points de vie, sans descendre sous 0. */
    public void damage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Les dégâts ne peuvent pas être négatifs");
        }
        hp = Math.max(0, hp - amount);
    }

    /** Rend des points de vie, sans dépasser le maximum. */
    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Le soin ne peut pas être négatif");
        }
        hp = Math.min(maxHp, hp + amount);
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
}
