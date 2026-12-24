package com.tilequest.entity;

import com.tilequest.GameContent;
import com.tilequest.data.ContentException;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.item.CoinEffect;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Tests des objets ramassés par le héros. */
public class ItemTest {

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros placé en (50, 50) sur une carte vide. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void touchedItemAppliesItsEffectOnce() {
        map.addEntity(new Item("coin", null, 55, 55, 10, 10, new CoinEffect(5)));
        world.update(0.1f);
        world.update(0.1f);
        assertEquals(5, world.getScore());
        assertTrue(map.getEntities().isEmpty());
    }

    @Test
    public void farItemStaysOnMap() {
        map.addEntity(new Item("coin", null, 120, 120, 10, 10, new CoinEffect(5)));
        world.update(0.1f);
        assertEquals(0, world.getScore());
        assertEquals(1, map.getEntities().size());
    }

    @Test
    public void itemsAreCreatedFromJson() {
        EntityFactory factory = createFactory();
        hero.damage(3);
        map.addEntity(factory.create("potion", 55, 55, Map.of()));
        map.addEntity(factory.create("coin", 50, 50, Map.of()));
        world.update(0.1f);
        assertEquals(5, hero.getHp());
        assertEquals(10, world.getScore());
    }

    @Test
    public void tiledPropertyReplacesJsonValue() {
        map.addEntity(createFactory().create("coin", 55, 55, Map.of("points", "50")));
        world.update(0.1f);
        assertEquals(50, world.getScore());
    }

    @Test(expected = ContentException.class)
    public void unknownEffectIsRejected() {
        createFactory().create("coin", 0, 0, Map.of("effect", "fly"));
    }

    /** Factory avec une potion qui soigne de 2 et une pièce qui rapporte 10 points. */
    private EntityFactory createFactory() {
        EntityFactory factory = new EntityFactory(new EntityCatalog("{"
            + " \"potion\": { \"kind\": \"item\", \"sprite\": \"potion.png\", \"width\": 10, \"height\": 10,"
            + " \"effect\": \"heal\", \"amount\": 2 },"
            + " \"coin\": { \"kind\": \"item\", \"sprite\": \"coin.png\", \"width\": 10, \"height\": 10,"
            + " \"effect\": \"coin\", \"points\": 10 } }"));
        GameContent.registerAll(factory);
        return factory;
    }
}
