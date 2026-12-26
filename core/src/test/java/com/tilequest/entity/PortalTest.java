package com.tilequest.entity;

import com.tilequest.GameContent;
import com.tilequest.data.ContentException;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

/** Tests des portails et du changement de carte. */
public class PortalTest {

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros placé en (50, 50) sur une carte vide. */
    @Before
    public void setUp() {
        map = new GameMap("village", "Village", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void touchedPortalRequestsTravel() {
        map.addEntity(new Portal("portal", null, 55, 55, 16, 16, "forest", "from_village"));
        world.update(0.1f);
        assertEquals("forest", world.getNextMapId());
        assertEquals("from_village", world.getNextSpawn());
    }

    @Test
    public void farPortalDoesNothing() {
        map.addEntity(new Portal("portal", null, 120, 120, 16, 16, "forest", "from_village"));
        world.update(0.1f);
        assertNull(world.getNextMapId());
    }

    @Test
    public void enteringMapPlacesHeroAndForgetsRequest() {
        GameMap forest = new GameMap("forest", "Forêt", null, 10, 10, 16);
        forest.addSpawn("from_village", 20, 30);
        world.requestTravel("forest", "from_village");
        world.enterMap(forest, world.getNextSpawn());
        assertSame(forest, world.getMap());
        assertEquals(20, hero.getBounds().x, 0.001f);
        assertEquals(30, hero.getBounds().y, 0.001f);
        assertNull(world.getNextMapId());
    }

    @Test
    public void portalIsCreatedFromJsonAndTiledProperties() {
        map.addEntity(createFactory().create("portal", 55, 55, Map.of("map", "forest", "spawn", "from_village")));
        world.update(0.1f);
        assertEquals("forest", world.getNextMapId());
    }

    @Test(expected = ContentException.class)
    public void portalWithoutMapIsRejected() {
        createFactory().create("portal", 0, 0, Map.of("spawn", "from_village"));
    }

    /** Factory avec un portail sans destination : elle est donnée par la carte. */
    private EntityFactory createFactory() {
        EntityFactory factory = new EntityFactory(new EntityCatalog(
            "{ \"portal\": { \"kind\": \"portal\", \"width\": 16, \"height\": 16 } }"));
        GameContent.registerAll(factory);
        return factory;
    }
}
