package com.tilequest.entity;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.move.MoveStrategy;
import com.tilequest.world.Direction;
import com.tilequest.world.World;

/** Un monstre : sa façon de bouger est donnée par une MoveStrategy (patron Strategy). */
public class Monster extends Creature {

    // Temps pendant lequel il reste sur la carte après sa mort, pour qu'on voie le dernier coup
    private static final float DEATH_TIME = 0.3f;

    private final MoveStrategy move;

    // Vie retirée au héros à chaque contact
    private final int contactDamage;

    // Recul quand le héros le frappe, en pixels
    private int recoil;

    // Points gagnés par le joueur quand il meurt
    private int points;

    // Temps écoulé depuis qu'il a blessé le héros, en secondes (très grand s'il ne l'a jamais fait)
    private float timeSinceHit = Float.MAX_VALUE;

    // Temps écoulé depuis que le héros l'a blessé, en secondes
    private float timeSinceHurt = Float.MAX_VALUE;

    /** Crée un monstre avec sa façon de se déplacer et ses dégâts. */
    public Monster(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed,
                   MoveStrategy move, int contactDamage) {
        super(type, sprite, x, y, width, height, maxHp, speed);
        if (move == null) {
            throw new IllegalArgumentException("Un monstre a besoin d'un déplacement");
        }
        if (contactDamage < 0) {
            throw new IllegalArgumentException("Les dégâts ne peuvent pas être négatifs");
        }
        this.move = move;
        this.contactDamage = contactDamage;
    }

    /** Donne son recul quand le héros le frappe. */
    public void setRecoil(int recoil) {
        if (recoil < 0) {
            throw new IllegalArgumentException("Le recul ne peut pas être négatif");
        }
        this.recoil = recoil;
    }

    /** Donne les points qu'il rapporte. */
    public void setPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Les points ne peuvent pas être négatifs");
        }
        this.points = points;
    }

    /** Laisse la stratégie choisir la direction. Un monstre mort ne bouge plus. */
    @Override
    protected Vector2 chooseDirection(float delta, World world) {
        return isDead() ? new Vector2() : move.chooseDirection(this, delta, world);
    }

    /** Fait passer le temps depuis les derniers coups, et retire le monstre peu après sa mort. */
    @Override
    protected void afterMove(float delta, World world) {
        timeSinceHit += delta;
        timeSinceHurt += delta;
        if (isDead() && timeSinceHurt >= DEATH_TIME) {
            remove();
        }
    }

    /** Se tourne vers le héros et le blesse, sauf si le monstre vient de mourir ou si le héros est intouchable. */
    @Override
    public void onTouchHero(World world) {
        Hero hero = world.getHero();
        if (isDead() || hero.isInvincible()) {
            return;
        }
        Vector2 center = bounds.getCenter(new Vector2());
        facing = Direction.fromVector(hero.getBounds().getCenter(new Vector2()).sub(center));
        hero.damage(contactDamage);
        timeSinceHit = 0;
    }

    public float getTimeSinceHit() {
        return timeSinceHit;
    }

    public float getTimeSinceHurt() {
        return timeSinceHurt;
    }

    /** Perd de la vie et recule, ou rapporte ses points s'il n'a plus de vie. */
    @Override
    public void onAttacked(int amount, World world) {
        if (isDead()) {
            return;
        }
        damage(amount);
        timeSinceHurt = 0;
        if (isDead()) {
            world.addScore(points);
        } else {
            stepBack(world);
        }
    }

    /** Recule à l'opposé du héros. */
    private void stepBack(World world) {
        Vector2 heroCenter = world.getHero().getBounds().getCenter(new Vector2());
        Direction direction = Direction.fromVector(bounds.getCenter(new Vector2()).sub(heroCenter));
        // Un pixel à la fois, pour s'arrêter juste contre les murs
        for (int i = 0; i < recoil; i++) {
            move(direction.getDx(), direction.getDy(), world);
        }
    }
}
