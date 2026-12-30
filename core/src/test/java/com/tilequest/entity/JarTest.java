package com.tilequest.entity;

import com.tilequest.GameContent;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.world.Direction;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests des vases que le héros peut casser. */
public class JarTest {

    private GameMap map;
    private Hero hero;
    private World world;
    private Jar jar;

    /** Héros en (50, 50) qui regarde vers le bas, avec un vase juste en dessous. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        hero.setAttack(1, 14, 0.4f);
        world = new World(hero);
        world.enterMap(map, "start");
        jar = new Jar("jar", "jar.png", 50, 37, 12, 12, "broken.png", 0.4f);
        map.addEntity(jar);
    }

    @Test
    public void wholeJarBlocksTheWay() {
        hero.addDirection(Direction.DOWN);
        world.update(0.1f);
        assertEquals(50, hero.getBounds().y, 0.001f);
        assertEquals("jar.png", jar.getSprite());
    }

    @Test
    public void attackedJarBreaksAndFreesTheWay() {
        hero.attack();
        world.update(0.1f);
        assertFalse(jar.isSolid());
        assertEquals("broken.png", jar.getSprite());
        hero.addDirection(Direction.DOWN);
        world.update(0.1f);
        assertEquals(40, hero.getBounds().y, 0.001f);
    }

    @Test
    public void brokenPiecesDisappear() {
        hero.attack();
        world.update(0.1f);
        assertEquals(1, map.getEntities().size());
        world.update(0.5f);
        assertTrue(map.getEntities().isEmpty());
    }

    @Test
    public void jarIsCreatedFromJson() {
        EntityFactory factory = new EntityFactory(new EntityCatalog("{ \"jar\": { \"kind\": \"jar\","
            + " \"sprite\": \"jar.png\", \"width\": 12, \"height\": 12,"
            + " \"brokenSprite\": \"broken.png\", \"brokenTime\": 0.4 } }"));
        GameContent.registerAll(factory);
        assertTrue(factory.create("jar", 0, 0, Map.of()).isSolid());
    }
}
