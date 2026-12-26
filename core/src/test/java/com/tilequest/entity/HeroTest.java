package com.tilequest.entity;

import com.tilequest.world.Direction;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests du déplacement du héros, de ses collisions et de sa vie. */
public class HeroTest {

    private static final float DELTA = 0.01f;

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros de 12 x 12 pixels, à 100 pixels par seconde, placé en (50, 50) sur une carte vide. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void heroMovesInAskedDirection() {
        hero.addDirection(Direction.RIGHT);
        world.update(0.1f);
        assertPosition(60, 50);
    }

    @Test
    public void heroStopsWhenNoKeyIsPressed() {
        hero.addDirection(Direction.RIGHT);
        world.update(0.1f);
        world.update(0.1f);
        assertPosition(60, 50);
    }

    @Test
    public void diagonalIsNotFasterThanStraightLine() {
        hero.addDirection(Direction.UP);
        hero.addDirection(Direction.RIGHT);
        world.update(0.1f);
        assertPosition(57.07f, 57.07f);
    }

    @Test
    public void heroIsStoppedByWall() {
        // Mur juste à droite du héros, à partir de x = 64
        map.setSolid(4, 3);
        hero.addDirection(Direction.RIGHT);
        world.update(0.1f);
        assertPosition(50, 50);
    }

    @Test
    public void heroSlidesAlongWall() {
        map.setSolid(4, 3);
        map.setSolid(4, 4);
        hero.addDirection(Direction.UP);
        hero.addDirection(Direction.RIGHT);
        world.update(0.1f);
        assertPosition(50, 57.07f);
    }

    @Test
    public void healGivesHpBackUpToTheMaximum() {
        hero.damage(3);
        hero.heal(2);
        assertEquals(5, hero.getHp());
        hero.heal(10);
        assertEquals(6, hero.getHp());
    }

    @Test
    public void deadHeroCannotBeHealed() {
        hero.damage(6);
        hero.heal(2);
        assertEquals(0, hero.getHp());
    }

    /** Vérifie la position du héros. */
    private void assertPosition(float x, float y) {
        assertEquals(x, hero.getBounds().x, DELTA);
        assertEquals(y, hero.getBounds().y, DELTA);
    }
}
