package com.tilequest.entity;

import com.tilequest.move.ChaseMove;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests du dash du héros. */
public class HeroDashTest {

    private static final float DELTA = 0.01f;

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros en (50, 100), tourné vers le bas : dash de 0,2 seconde, puis 1 seconde de recharge. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 100);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        hero.setDash(100, 0.2f, 1);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void heroDashesWhereHeLooks() {
        dash();
        assertTrue(hero.isDashing());
        assertEquals(90, hero.getBounds().y, DELTA);
    }

    @Test
    public void dashStopsAndMustReload() {
        dash();
        world.update(0.3f);
        assertFalse(hero.isDashing());
        float y = hero.getBounds().y;
        dash();
        assertEquals(y, hero.getBounds().y, DELTA);

        // La recharge est finie
        assertTrue(hero.getDashCharge() < 1);
        world.update(1);
        assertEquals(1, hero.getDashCharge(), DELTA);
        dash();
        assertEquals(y - 10, hero.getBounds().y, DELTA);
    }

    @Test
    public void dashDoesNotCrossWalls() {
        map.setSolid(3, 5);
        dash();
        assertEquals(100, hero.getBounds().y, DELTA);
    }

    @Test
    public void heroCannotBeHurtDuringDash() {
        map.addEntity(new Monster("slime", null, 50, 85, 12, 12, 2, 50, new ChaseMove(1), 2));
        dash();
        assertEquals(6, hero.getHp());
        world.update(0.3f);
        assertEquals(4, hero.getHp());
    }

    /** Le joueur appuie sur la touche pour foncer. */
    private void dash() {
        hero.dash();
        world.update(0.1f);
    }
}
