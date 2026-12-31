package com.tilequest.entity;

import com.tilequest.move.ChaseMove;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Tests du shuriken lancé par le héros. */
public class ProjectileTest {

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros en (50, 130), tourné vers le bas : 3 points de dégâts, 100 pixels de portée, 20 s d'attente. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 130);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        hero.setThrow("shuriken.png", 3, 100, 100, 20);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void shurikenHurtsAFarMonster() {
        Monster monster = addMonster(50, 70);
        throwShuriken();
        updateTimes(10);
        assertEquals(1, monster.getHp());
        assertEquals(1, map.getEntities().size());
    }

    @Test
    public void shurikenStopsOnTheFirstMonster() {
        Monster first = addMonster(50, 90);
        Monster second = addMonster(50, 70);
        throwShuriken();
        updateTimes(10);
        assertEquals(1, first.getHp());
        assertEquals(4, second.getHp());
    }

    @Test
    public void shurikenStopsAgainstWall() {
        map.setSolid(3, 6);
        Monster monster = addMonster(50, 70);
        throwShuriken();
        updateTimes(10);
        assertEquals(4, monster.getHp());
        assertEquals(1, map.getEntities().size());
    }

    @Test
    public void shurikenDisappearsAtTheEndOfItsRange() {
        throwShuriken();
        assertEquals(1, map.getEntities().size());
        updateTimes(10);
        assertTrue(map.getEntities().isEmpty());
    }

    @Test
    public void monsterStepsBackAwayFromTheHero() {
        Monster monster = addMonster(50, 70);
        monster.setRecoil(10);
        throwShuriken();
        // Pendant le vol, le héros passe sous le monstre en regardant toujours vers le bas
        hero.setPosition(50, 30);
        updateTimes(10);
        assertEquals(80, monster.getBounds().y, 0.01f);
    }

    @Test
    public void heroWaitsBeforeThrowingAgain() {
        throwShuriken();
        assertEquals(20, hero.getThrowWait(), 0.01f);
        updateTimes(100);
        throwShuriken();
        assertTrue(map.getEntities().isEmpty());

        // Les 20 secondes sont passées
        updateTimes(100);
        throwShuriken();
        assertEquals(1, map.getEntities().size());
    }

    /** Ajoute un monstre de 12 x 12 pixels, avec 4 points de vie, qui reste sur place. */
    private Monster addMonster(float x, float y) {
        Monster monster = new Monster("slime", null, x, y, 12, 12, 4, 50, new ChaseMove(1), 1);
        map.addEntity(monster);
        return monster;
    }

    /** Le joueur appuie sur la touche pour lancer. */
    private void throwShuriken() {
        hero.throwShuriken();
        world.update(0.1f);
    }

    /** Fait avancer la partie de plusieurs images de 0,1 seconde. */
    private void updateTimes(int count) {
        for (int i = 0; i < count; i++) {
            world.update(0.1f);
        }
    }
}
