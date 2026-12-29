package com.tilequest.entity;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.tilequest.world.Direction;
import com.tilequest.world.World;

/** Le personnage joué au clavier. */
public class Hero extends Creature {

    // Attaque : dégâts, portée en pixels et temps entre deux coups en secondes
    private int attackDamage;
    private float attackRange;
    private float attackCooldown;

    // Temps pendant lequel il est intouchable après un coup, en secondes
    private float invincibleTime;

    // Somme des directions demandées pendant l'image
    private final Vector2 wanted = new Vector2();

    // Vrai pendant l'image où le joueur appuie sur la touche pour parler
    private boolean interacting;

    // Coup demandé pendant l'image, et temps avant de pouvoir frapper à nouveau
    private boolean wantsAttack;
    private float attackWait;

    // Temps restant avant de pouvoir être blessé à nouveau
    private float invincibleLeft;

    /** Crée le héros. */
    public Hero(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed) {
        super(type, sprite, x, y, width, height, maxHp, speed);
    }

    /** Donne les valeurs de son attaque. */
    public void setAttack(int damage, float range, float cooldown) {
        if (damage < 0 || range < 0 || cooldown < 0) {
            throw new IllegalArgumentException("Les valeurs de l'attaque ne peuvent pas être négatives");
        }
        attackDamage = damage;
        attackRange = range;
        attackCooldown = cooldown;
    }

    /** Donne la durée pendant laquelle il est intouchable après un coup. */
    public void setInvincibleTime(float time) {
        if (time < 0) {
            throw new IllegalArgumentException("La durée ne peut pas être négative");
        }
        invincibleTime = time;
    }

    /** Ajoute une direction demandée au clavier : deux touches à la fois donnent une diagonale. */
    public void addDirection(Direction direction) {
        if (direction == null) {
            throw new IllegalArgumentException("La direction ne peut pas être nulle");
        }
        wanted.add(direction.getDx(), direction.getDy());
    }

    /** Indique si le héros veut parler pendant cette image. */
    public void setInteracting(boolean interacting) {
        this.interacting = interacting;
    }

    public boolean isInteracting() {
        return interacting;
    }

    /** Renvoie les directions demandées pendant l'image, puis les oublie. */
    @Override
    protected Vector2 chooseDirection(float delta, World world) {
        Vector2 direction = new Vector2(wanted);
        wanted.setZero();
        return direction;
    }

    // Attaque

    /** Demande de frapper pendant cette image. */
    public void attack() {
        wantsAttack = true;
    }

    /** Fait passer le temps, puis frappe si le joueur l'a demandé et si le coup précédent est fini. */
    @Override
    protected void afterMove(float delta, World world) {
        invincibleLeft = Math.max(0, invincibleLeft - delta);
        attackWait = Math.max(0, attackWait - delta);
        if (wantsAttack && !isAttacking()) {
            strike(world);
        }
        wantsAttack = false;
    }

    /** Touche toutes les entités qui sont dans la zone d'attaque. */
    private void strike(World world) {
        attackWait = attackCooldown;
        Rectangle area = getAttackArea();
        for (Entity entity : world.getMap().getEntities()) {
            if (area.overlaps(entity.getBounds())) {
                entity.onAttacked(attackDamage, world);
            }
        }
    }

    /** Renvoie la zone du héros, agrandie de la portée du côté où il regarde. */
    private Rectangle getAttackArea() {
        Rectangle area = new Rectangle(bounds);
        area.width += Math.abs(facing.getDx()) * attackRange;
        area.height += Math.abs(facing.getDy()) * attackRange;
        // Vers la gauche ou le bas, la zone commence avant le héros
        if (facing == Direction.LEFT) {
            area.x -= attackRange;
        } else if (facing == Direction.DOWN) {
            area.y -= attackRange;
        }
        return area;
    }

    /** Indique si le héros est en train de frapper. */
    public boolean isAttacking() {
        return attackWait > 0;
    }

    // Vie

    /** Perd de la vie, puis devient intouchable un instant : sinon un contact ferait mal à chaque image. */
    @Override
    public void damage(int amount) {
        if (!isInvincible()) {
            super.damage(amount);
            invincibleLeft = invincibleTime;
        }
    }

    /** Indique si le héros vient d'être blessé et ne peut pas l'être à nouveau. */
    public boolean isInvincible() {
        return invincibleLeft > 0;
    }
}
