package com.tilequest.move;

import com.badlogic.gdx.math.Rectangle;
import com.tilequest.entity.Hero;
import com.tilequest.entity.Monster;
import com.tilequest.world.Direction;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests des déplacements des monstres. */
public class MoveStrategyTest {

    private static final float DELTA = 0.01f;

    private GameMap map;
    private World world;

    /** Carte vide de 160 x 160 pixels, avec le héros en (100, 50). */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 100, 50);
        world = new World(new Hero("hero", null, 0, 0, 12, 12, 6, 100));
        world.enterMap(map, "start");
    }

    @Test
    public void chaserGoesTowardsCloseHero() {
        Monster monster = addMonster(50, 50, new ChaseMove(80));
        world.update(0.1f);
        assertEquals(55, monster.getBounds().x, DELTA);
        assertEquals(50, monster.getBounds().y, DELTA);
    }

    @Test
    public void chaserIgnoresFarHero() {
        Monster monster = addMonster(50, 50, new ChaseMove(30));
        world.update(0.1f);
        assertEquals(50, monster.getBounds().x, DELTA);
        assertFalse(monster.isMoving());
    }

    @Test
    public void chaserStopsAgainstHero() {
        Monster monster = addMonster(95, 50, new ChaseMove(80));
        world.update(0.1f);
        assertEquals(95, monster.getBounds().x, DELTA);
    }

    @Test
    public void guardAttacksHeroInItsZone() {
        Monster monster = addMonster(60, 50, new GuardMove(45));
        world.update(0.1f);
        assertEquals(65, monster.getBounds().x, DELTA);
    }

    @Test
    public void guardIgnoresHeroOutOfItsZone() {
        Monster monster = addMonster(50, 50, new GuardMove(45));
        world.update(0.1f);
        assertFalse(monster.isMoving());
    }

    @Test
    public void guardGoesBackToItsPost() {
        Monster monster = addMonster(60, 50, new GuardMove(45));
        updateTimes(4);
        assertEquals(80, monster.getBounds().x, DELTA);

        // Le héros sort de la zone
        world.getHero().setPosition(100, 140);
        updateTimes(6);
        assertEquals(60, monster.getBounds().x, DELTA);
        assertFalse(monster.isMoving());
    }

    @Test
    public void patrolTurnsBackAtTheEnd() {
        Monster monster = addMonster(50, 100, new PatrolMove(Direction.RIGHT, 20));
        updateTimes(4);
        assertEquals(70, monster.getBounds().x, DELTA);
        updateTimes(4);
        assertEquals(50, monster.getBounds().x, DELTA);
        updateTimes(1);
        assertEquals(55, monster.getBounds().x, DELTA);
    }

    @Test
    public void patrolTurnsBackAgainstWall() {
        // Mur à partir de x = 64 : le monstre est déjà contre lui
        map.setSolid(4, 6);
        Monster monster = addMonster(52, 98, new PatrolMove(Direction.RIGHT, 40));
        updateTimes(2);
        assertEquals(47, monster.getBounds().x, DELTA);
    }

    @Test
    public void wandererWalksThenPauses() {
        Monster monster = addMonster(80, 80, new WanderMove(1));
        world.update(0.1f);
        assertTrue(monster.isMoving());
        world.update(1);
        assertFalse(monster.isMoving());
    }

    @Test
    public void wandererStaysOnTheMap() {
        Monster monster = addMonster(80, 80, new WanderMove(0.5f));
        for (int i = 0; i < 1000; i++) {
            world.update(0.05f);
            Rectangle bounds = monster.getBounds();
            assertFalse(map.isSolid(bounds));
        }
    }

    /** Ajoute sur la carte un monstre de 12 x 12 pixels, à 50 pixels par seconde. */
    private Monster addMonster(float x, float y, MoveStrategy move) {
        Monster monster = new Monster("slime", null, x, y, 12, 12, 2, 50, move, 0);
        map.addEntity(monster);
        return monster;
    }

    /** Fait avancer la partie de plusieurs images de 0,1 seconde. */
    private void updateTimes(int count) {
        for (int i = 0; i < count; i++) {
            world.update(0.1f);
        }
    }
}
