package com.tilequest.world;

import com.tilequest.entity.Entity;
import com.tilequest.entity.Hero;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Tests de la partie en cours. */
public class WorldTest {

    private GameMap map;
    private World world;
    private TestListener listener;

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

    /** Monstre qui retire de la vie au héros à chaque contact. */
    private static class HurtingEntity extends TestEntity {
        private final int damage;

        HurtingEntity(int damage) {
            super(55, 55);
            this.damage = damage;
        }

        @Override
        public void onTouchHero(World world) {
            world.getHero().damage(damage);
        }
    }

    /** Listener qui note les événements reçus. */
    private static class TestListener implements GameListener {
        private final List<String> events = new ArrayList<>();

        @Override
        public void onHeroHurt() {
            events.add("hurt");
        }

        @Override
        public void onMapChanged(GameMap map) {
            events.add("map " + map.getId());
        }

        @Override
        public void onGameEnded(GameStatus status) {
            events.add("end " + status);
        }
    }

    /** Héros de 6 points de vie placé en (50, 50) sur une carte vide. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        world = new World(new Hero("hero", null, 0, 0, 12, 12, 6, 100));
        world.enterMap(map, "start");
        listener = new TestListener();
        world.addListener(listener);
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

    @Test
    public void hurtHeroIsNotified() {
        map.addEntity(new HurtingEntity(1));
        world.update(0.1f);
        assertEquals(List.of("hurt"), listener.events);
        assertEquals(GameStatus.PLAYING, world.getStatus());
    }

    @Test
    public void gameIsLostWhenHeroHasNoHpLeft() {
        map.addEntity(new HurtingEntity(6));
        world.update(0.1f);
        assertEquals(GameStatus.LOST, world.getStatus());
        assertEquals(List.of("hurt", "end LOST"), listener.events);
    }

    @Test
    public void gameEndsOnlyOnce() {
        world.win();
        world.win();
        assertEquals(GameStatus.WON, world.getStatus());
        assertEquals(List.of("end WON"), listener.events);
    }

    @Test
    public void nothingMovesWhenGameIsOver() {
        world.win();
        world.getHero().addDirection(Direction.RIGHT);
        world.update(0.1f);
        assertEquals(50, world.getHero().getBounds().x, 0.001f);
    }

    @Test
    public void oldMapCannotTouchHeroAfterMapChange() {
        GameMap forest = new GameMap("forest", "Forêt", null, 10, 10, 16);
        forest.addSpawn("start", 50, 50);
        // Un portail, puis une entité placée là où le héros arrive
        map.addEntity(new TestEntity(55, 55) {
            @Override
            public void onTouchHero(World world) {
                world.enterMap(forest, "start");
            }
        });
        TestEntity other = new TestEntity(55, 55);
        map.addEntity(other);

        world.update(0.1f);
        assertEquals(forest, world.getMap());
        assertEquals(0, other.touches);
        assertEquals(List.of("map forest"), listener.events);
    }
}
