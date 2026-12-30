package com.tilequest.entity;

import com.tilequest.move.ChaseMove;
import com.tilequest.world.Direction;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests de l'attaque du héros et de la mort des monstres. */
public class HeroAttackTest {

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros en (50, 50) : 1 point de dégâts, 14 pixels de portée, un coup toutes les 0,4 seconde. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        hero.setAttack(1, 14, 0.4f);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void heroHitsMonsterInFrontOfHim() {
        // Le héros regarde vers le bas au départ
        Monster monster = addMonster(50, 30);
        attack();
        assertEquals(1, monster.getHp());
    }

    @Test
    public void heroMissesMonsterBehindHim() {
        Monster monster = addMonster(50, 70);
        attack();
        assertEquals(2, monster.getHp());
    }

    @Test
    public void heroMissesMonsterOutOfRange() {
        Monster monster = addMonster(50, 20);
        attack();
        assertEquals(2, monster.getHp());
    }

    @Test
    public void heroHitsOnTheSideHeFaces() {
        // Un pas à droite : le héros arrive en (60, 50)
        Monster right = addMonster(80, 50);
        Monster left = addMonster(40, 50);
        hero.addDirection(Direction.RIGHT);
        attack();
        assertEquals(1, right.getHp());
        assertEquals(2, left.getHp());
    }

    @Test
    public void heroWaitsBetweenTwoHits() {
        Monster monster = addMonster(50, 30);
        attack();
        attack();
        assertTrue(hero.isAttacking());
        assertEquals(1, monster.getHp());
    }

    @Test
    public void attackProgressGoesFromStartToEnd() {
        attack();
        assertEquals(0, hero.getAttackProgress(), 0.01f);
        world.update(0.2f);
        assertEquals(0.5f, hero.getAttackProgress(), 0.01f);
        world.update(0.3f);
        assertEquals(1, hero.getAttackProgress(), 0.01f);
    }

    @Test
    public void monsterWithoutHpLeavesTheMap() {
        Monster monster = addMonster(50, 30);
        attack();
        world.update(0.5f);
        assertFalse(hero.isAttacking());
        attack();
        assertTrue(monster.isDead());
        assertEquals(1, map.getEntities().size());

        // Il disparaît juste après, le temps de voir le coup
        world.update(0.3f);
        assertTrue(map.getEntities().isEmpty());
    }

    @Test
    public void monsterStepsBackWhenHit() {
        Monster monster = addMonster(50, 36);
        monster.setRecoil(10);
        attack();
        assertEquals(26, monster.getBounds().y, 0.01f);
    }

    @Test
    public void monsterStopsAgainstWall() {
        // Mur sous le monstre, jusqu'à y = 32
        map.setSolid(3, 1);
        Monster monster = addMonster(50, 36);
        monster.setRecoil(10);
        attack();
        assertEquals(32, monster.getBounds().y, 0.01f);
    }

    @Test
    public void deadMonsterCannotBeHitAgain() {
        Monster monster = addMonster(50, 36);
        monster.setPoints(30);
        monster.onAttacked(2, world);
        monster.onAttacked(2, world);
        assertEquals(30, world.getScore());
        assertEquals(0, monster.getTimeSinceHurt(), 0.01f);
    }

    @Test
    public void monsterGivesPointsOnlyWhenItDies() {
        Monster monster = addMonster(50, 36);
        monster.setPoints(30);
        attack();
        assertEquals(0, world.getScore());
        world.update(0.5f);
        attack();
        assertEquals(30, world.getScore());
    }

    /** Ajoute un monstre de 12 x 12 pixels, avec 2 points de vie, qui reste sur place. */
    private Monster addMonster(float x, float y) {
        Monster monster = new Monster("slime", null, x, y, 12, 12, 2, 50, new ChaseMove(1), 1);
        map.addEntity(monster);
        return monster;
    }

    /** Le joueur appuie sur la touche pour frapper. */
    private void attack() {
        hero.attack();
        world.update(0.1f);
    }
}
