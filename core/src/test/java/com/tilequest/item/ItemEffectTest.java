package com.tilequest.item;

import com.tilequest.entity.Boss;
import com.tilequest.entity.Hero;
import com.tilequest.entity.Item;
import com.tilequest.move.ChaseMove;
import com.tilequest.world.GameMap;
import com.tilequest.world.GameStatus;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests des effets des objets. */
public class ItemEffectTest {

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros de 6 points de vie sur une carte vide. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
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
    public void potionStaysWhileTheHeroHasAllHisLife() {
        map.addEntity(new Item("potion", null, 55, 55, 10, 10, new HealEffect(2)));
        world.update(0.1f);
        assertEquals(1, map.getEntities().size());

        // Blessé, il peut la ramasser
        hero.damage(2);
        world.update(0.1f);
        assertEquals(6, hero.getHp());
        assertEquals(0, map.getEntities().size());
    }

    @Test
    public void coinAddsPoints() {
        new CoinEffect(10).apply(world);
        new CoinEffect(10).apply(world);
        assertEquals(20, world.getScore());
    }

    @Test
    public void treasureWinsTheGame() {
        map.addEntity(new Item("treasure", null, 55, 55, 14, 12, new VictoryEffect()));
        world.update(0.1f);
        assertEquals(GameStatus.WON, world.getStatus());
    }

    @Test
    public void treasureStaysClosedWhileTheBossIsAlive() {
        Boss boss = new Boss("boss", null, 120, 120, 12, 12, 1, 50, new ChaseMove(1), 2);
        map.addEntity(boss);
        map.addEntity(new Item("treasure", null, 55, 55, 14, 12, new VictoryEffect()));
        world.update(0.1f);
        assertEquals(GameStatus.PLAYING, world.getStatus());
        assertEquals(2, map.getEntities().size());

        // Le boss meurt : le trésor s'ouvre
        boss.onAttacked(1, world);
        world.update(0.1f);
        world.update(0.1f);
        assertEquals(GameStatus.WON, world.getStatus());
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
