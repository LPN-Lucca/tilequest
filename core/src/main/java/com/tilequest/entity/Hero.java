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

    // Shuriken : image, dégâts, vitesse, portée en pixels et temps de recharge en secondes
    private String throwSprite;
    private int throwDamage;
    private float throwSpeed;
    private float throwRange;
    private float throwCooldown;

    // Dash : vitesse en plus, durée et temps de recharge en secondes
    private float dashSpeed;
    private float dashTime;
    private float dashCooldown;

    // Temps pendant lequel il est intouchable après un coup, en secondes
    private float invincibleTime;

    // Somme des directions demandées pendant l'image
    private final Vector2 wanted = new Vector2();

    // Vrai pendant l'image où le joueur appuie sur la touche pour parler
    private boolean interacting;

    // Coup demandé pendant l'image, et temps avant de pouvoir frapper à nouveau
    private boolean wantsAttack;
    private float attackWait;

    // Lancer demandé pendant l'image, et temps avant de pouvoir lancer à nouveau
    private boolean wantsThrow;
    private float throwWait;

    // Dash demandé pendant l'image, temps restant du dash, et temps avant le prochain
    private boolean wantsDash;
    private float dashLeft;
    private float dashWait;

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

    /** Donne les valeurs de son shuriken. */
    public void setThrow(String sprite, int damage, float speed, float range, float cooldown) {
        if (damage < 0 || speed <= 0 || range <= 0 || cooldown < 0) {
            throw new IllegalArgumentException("Les valeurs du shuriken ne sont pas correctes");
        }
        throwSprite = sprite;
        throwDamage = damage;
        throwSpeed = speed;
        throwRange = range;
        throwCooldown = cooldown;
    }

    /** Donne les valeurs de son dash. */
    public void setDash(float speed, float time, float cooldown) {
        if (speed < 0 || time < 0 || cooldown < 0) {
            throw new IllegalArgumentException("Les valeurs du dash ne peuvent pas être négatives");
        }
        dashSpeed = speed;
        dashTime = time;
        dashCooldown = cooldown;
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

    /** Demande de lancer un shuriken pendant cette image. */
    public void throwShuriken() {
        wantsThrow = true;
    }

    /** Demande de faire un dash pendant cette image. */
    public void dash() {
        wantsDash = true;
    }

    /** Fait passer le temps, puis frappe, lance ou fonce si le joueur l'a demandé et si l'attaque est prête. */
    @Override
    protected void afterMove(float delta, World world) {
        invincibleLeft = Math.max(0, invincibleLeft - delta);
        attackWait = Math.max(0, attackWait - delta);
        if (wantsAttack && !isAttacking()) {
            strike(world);
        }
        wantsAttack = false;

        throwWait = Math.max(0, throwWait - delta);
        if (wantsThrow && throwWait == 0) {
            launch(world);
        }
        wantsThrow = false;

        updateDash(delta, world);
    }

    /** Commence le dash s'il est demandé et prêt, puis fonce du côté où le héros regarde. */
    private void updateDash(float delta, World world) {
        dashLeft = Math.max(0, dashLeft - delta);
        dashWait = Math.max(0, dashWait - delta);
        if (wantsDash && dashWait == 0) {
            dashLeft = dashTime;
            dashWait = dashCooldown;
        }
        wantsDash = false;
        if (isDashing()) {
            move(facing.getDx() * dashSpeed * delta, facing.getDy() * dashSpeed * delta, world);
        }
    }

    /** Renvoie la recharge du dash : 0 juste après, 1 quand il est prêt. */
    public float getDashCharge() {
        return dashWait > 0 ? 1 - dashWait / dashCooldown : 1;
    }

    /** Indique si le héros est en train de foncer. */
    public boolean isDashing() {
        return dashLeft > 0;
    }

    /** Ajoute sur la carte un shuriken qui part devant le héros. */
    private void launch(World world) {
        throwWait = throwCooldown;
        world.getMap().addEntity(new Projectile("shuriken", throwSprite, bounds.x, bounds.y,
            bounds.width, bounds.height, facing, throwDamage, throwSpeed, throwRange));
    }

    /** Renvoie le temps avant de pouvoir lancer à nouveau, ou 0 si le shuriken est prêt. */
    public float getThrowWait() {
        return throwWait;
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

    /** Renvoie l'avancement du coup : 0 au début, 1 quand il est fini. */
    public float getAttackProgress() {
        return isAttacking() ? 1 - attackWait / attackCooldown : 1;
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

    /** Indique si le héros ne peut pas être blessé : juste après un coup, ou pendant un dash. */
    public boolean isInvincible() {
        return invincibleLeft > 0 || isDashing();
    }
}
