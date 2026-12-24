package com.tilequest.item;

import com.tilequest.entity.Hero;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests des effets des objets. */
public class ItemEffectTest {

    private Hero hero;
    private World world;

    /** Héros de 6 points de vie sur une carte vide. */
    @Before
    public void setUp() {
        GameMap map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void healGivesBackLife() {
        hero.damage(4);
        new HealEffect(3).apply(world);
        assertEquals(5, hero.getHp());
    }

    @Test
    public void healDoesNotGoAboveMaximum() {
        hero.damage(1);
        new HealEffect(3).apply(world);
        assertEquals(6, hero.getHp());
    }

    @Test
    public void coinAddsPoints() {
        new CoinEffect(10).apply(world);
        new CoinEffect(10).apply(world);
        assertEquals(20, world.getScore());
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroHealIsRejected() {
        new HealEffect(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeCoinIsRejected() {
        new CoinEffect(-5);
    }
}
