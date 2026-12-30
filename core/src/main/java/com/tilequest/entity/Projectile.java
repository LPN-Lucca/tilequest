package com.tilequest.entity;

import com.tilequest.world.Direction;
import com.tilequest.world.World;

/** Une arme lancée par le héros : elle vole tout droit et blesse le premier monstre touché. */
public class Projectile extends Entity {

    // Statistiques
    private final Direction direction;
    private final int damage;
    private final float speed;

    // Distance qu'il peut encore parcourir, en pixels
    private float distanceLeft;

    /** Crée un projectile qui part dans une direction. */
    public Projectile(String type, String sprite, float x, float y, float width, float height, Direction direction,
                      int damage, float speed, float range) {
        super(type, sprite, x, y, width, height);
        if (direction == null) {
            throw new IllegalArgumentException("Un projectile a besoin d'une direction");
        }
        this.direction = direction;
        this.damage = damage;
        this.speed = speed;
        this.distanceLeft = range;
    }

    /** Avance, puis disparaît contre un mur, sur un monstre ou au bout de sa portée. */
    @Override
    public void update(float delta, World world) {
        float distance = speed * delta;
        setPosition(bounds.x + direction.getDx() * distance, bounds.y + direction.getDy() * distance);
        distanceLeft -= distance;
        if (distanceLeft <= 0 || world.isSolid(bounds)) {
            remove();
        } else {
            hitMonster(world);
        }
    }

    /** Blesse le premier monstre touché, s'il y en a un. */
    private void hitMonster(World world) {
        for (Entity entity : world.getMap().getEntities()) {
            if (entity instanceof Monster && !((Monster) entity).isDead() && bounds.overlaps(entity.getBounds())) {
                entity.onAttacked(damage, world);
                remove();
                return;
            }
        }
    }
}
