package com.tilequest.entity;

import com.badlogic.gdx.math.Vector2;
import com.tilequest.move.MoveStrategy;
import com.tilequest.world.World;

/** Le boss : un monstre qui devient enragé quand il lui reste peu de vie. */
public class Boss extends Monster {

    // Rage : vie qui la déclenche, puis nouvelle image, nouvelle vitesse et nouveau déplacement
    private int rageHp;
    private String rageSprite;
    private float rageSpeed;
    private MoveStrategy rageMove;

    // État
    private boolean enraged;

    /** Crée le boss avec les mêmes valeurs qu'un monstre. */
    public Boss(String type, String sprite, float x, float y, float width, float height, int maxHp, float speed,
                MoveStrategy move, int contactDamage) {
        super(type, sprite, x, y, width, height, maxHp, speed, move, contactDamage);
    }

    /** Donne les valeurs de sa rage. */
    public void setRage(int hp, String sprite, float speed, MoveStrategy move) {
        if (move == null) {
            throw new IllegalArgumentException("La rage a besoin d'un déplacement");
        }
        rageHp = hp;
        rageSprite = sprite;
        rageSpeed = speed;
        rageMove = move;
    }

    /** Perd de la vie, et devient enragé s'il lui en reste peu. */
    @Override
    public void damage(int amount) {
        super.damage(amount);
        if (hp <= rageHp && !isDead()) {
            enraged = true;
            speed = rageSpeed;
        }
    }

    /** Change de stratégie quand il est enragé (patron Strategy). */
    @Override
    protected Vector2 chooseDirection(float delta, World world) {
        if (enraged && !isDead()) {
            return rageMove.chooseDirection(this, delta, world);
        }
        return super.chooseDirection(delta, world);
    }

    /** Renvoie l'image à dessiner, différente quand il est enragé. */
    @Override
    public String getSprite() {
        return enraged ? rageSprite : super.getSprite();
    }

    public boolean isEnraged() {
        return enraged;
    }
}
