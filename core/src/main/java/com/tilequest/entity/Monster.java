package com.tilequest.entity;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.move.MoveStrategy;
import com.tilequest.world.Direction;
import com.tilequest.world.World;

/** Un monstre : sa façon de bouger est donnée par une MoveStrategy (patron Strategy). */
public class Monster extends Creature {

    private final MoveStrategy move;

    // Vie retirée au héros à chaque contact
    private final int contactDamage;

    // Recul quand le héros le frappe, en pixels
    private int recoil;

    // Points gagnés par le joueur quand il meurt
    private int points;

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

    /** Laisse la stratégie choisir la direction. */
    @Override
    protected Vector2 chooseDirection(float delta, World world) {
        return move.chooseDirection(this, delta, world);
    }

    /** Blesse le héros, sauf si le monstre vient de mourir. */
    @Override
    public void onTouchHero(World world) {
        if (!isDead()) {
            world.getHero().damage(contactDamage);
        }
    }

    /** Perd de la vie et recule, ou rapporte ses points et disparaît s'il n'a plus de vie. */
    @Override
    public void onAttacked(int amount, World world) {
        damage(amount);
        if (isDead()) {
            world.addScore(points);
            remove();
        } else {
            stepBack(world);
        }
    }

    /** Recule dans la direction où le héros regarde. */
    private void stepBack(World world) {
        Direction direction = world.getHero().getFacing();
        // Un pixel à la fois, pour s'arrêter juste contre les murs
        for (int i = 0; i < recoil; i++) {
            move(direction.getDx(), direction.getDy(), world);
        }
    }
}
