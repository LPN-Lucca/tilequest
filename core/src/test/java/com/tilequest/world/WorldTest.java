package com.tilequest.world;

import com.tilequest.entity.Entity;
import com.tilequest.entity.Hero;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Tests de la partie en cours. */
public class WorldTest {

    private GameMap map;
    private World world;

    /** Entité qui compte ses contacts avec le héros et disparaît au premier. */
    private static class TestEntity extends Entity {
        private int touches;

        TestEntity(float x, float y) {
            super("test", null, x, y, 12, 12);
        }

        @Override
        public void onTouchHero(World world) {
            touches++;
            remove();
        }
    }

    /** Héros placé en (50, 50) sur une carte vide. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        world = new World(new Hero("hero", null, 0, 0, 12, 12, 6, 100));
        world.enterMap(map, "start");
    }

    @Test
    public void scoreStartsAtZeroThenAddsUp() {
        assertEquals(0, world.getScore());
        world.addScore(10);
        world.addScore(5);
        assertEquals(15, world.getScore());
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativePointsAreRejected() {
        world.addScore(-1);
    }

    @Test
    public void touchedEntityReactsThenDisappears() {
        TestEntity entity = new TestEntity(55, 55);
        map.addEntity(entity);
        world.update(0.1f);
        world.update(0.1f);
        assertEquals(1, entity.touches);
        assertTrue(map.getEntities().isEmpty());
    }

    @Test
    public void farEntityDoesNotReact() {
        TestEntity entity = new TestEntity(100, 100);
        map.addEntity(entity);
        world.update(0.1f);
        assertEquals(0, entity.touches);
        assertEquals(1, map.getEntities().size());
    }
}
