package com.tilequest.entity;

import com.tilequest.GameContent;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests de la rage du boss, créé à partir du JSON. */
public class BossTest {

    private Boss boss;
    private World world;

    /** Boss à 50 pixels du héros : il garde une zone de 30 pixels et s'énerve à 4 points de vie. */
    @Before
    public void setUp() {
        EntityFactory factory = new EntityFactory(new EntityCatalog("{ \"boss\": { \"kind\": \"boss\","
            + " \"sprite\": \"boss.png\", \"width\": 12, \"height\": 12, \"hp\": 8, \"speed\": 50,"
            + " \"damage\": 2, \"recoil\": 0, \"points\": 200, \"move\": \"guard\", \"range\": 30,"
            + " \"rageHp\": 4, \"rageSprite\": \"rage.png\", \"rageSpeed\": 70, \"rageRange\": 100 } }"));
        GameContent.registerAll(factory);
        boss = (Boss) factory.create("boss", 50, 50, Map.of());

        GameMap map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 100, 50);
        map.addEntity(boss);
        world = new World(new Hero("hero", null, 0, 0, 12, 12, 6, 100));
        world.enterMap(map, "start");
    }

    @Test
    public void calmBossGuardsItsZone() {
        boss.damage(3);
        world.update(0.1f);
        assertFalse(boss.isEnraged());
        assertEquals("boss.png", boss.getSprite());
        assertEquals(50, boss.getBounds().x, 0.01f);
    }

    @Test
    public void enragedBossLeavesItsZoneAndRunsFaster() {
        boss.damage(4);
        world.update(0.1f);
        assertTrue(boss.isEnraged());
        assertEquals("rage.png", boss.getSprite());
        assertEquals(57, boss.getBounds().x, 0.01f);
    }

    @Test
    public void bossDiesLikeAMonster() {
        boss.onAttacked(8, world);
        assertEquals(200, world.getScore());
        world.update(0.3f);
        assertTrue(boss.isRemoved());
    }
}
