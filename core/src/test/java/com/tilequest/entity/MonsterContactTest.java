package com.tilequest.entity;

import com.tilequest.move.ChaseMove;
import com.tilequest.world.Direction;
import com.tilequest.world.GameMap;
import com.tilequest.world.GameStatus;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests des dégâts des monstres quand ils touchent le héros. */
public class MonsterContactTest {

    private GameMap map;
    private Hero hero;
    private World world;

    /** Héros avec 6 points de vie, intouchable 1 seconde après un coup. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        hero.setAttack(1, 14, 0.4f);
        hero.setInvincibleTime(1);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void monsterHurtsHeroOnContact() {
        addMonster(55, 2);
        world.update(0.1f);
        assertEquals(4, hero.getHp());
        assertTrue(hero.isInvincible());
    }

    @Test
    public void farMonsterDoesNotHurtHero() {
        addMonster(100, 2);
        world.update(0.1f);
        assertEquals(6, hero.getHp());
    }

    @Test
    public void heroIsInvincibleJustAfterAHit() {
        addMonster(55, 2);
        world.update(0.1f);
        world.update(0.1f);
        assertEquals(4, hero.getHp());
    }

    @Test
    public void heroIsHurtAgainWhenTimeIsOver() {
        addMonster(55, 2);
        world.update(0.1f);
        world.update(1.1f);
        assertEquals(2, hero.getHp());
    }

    @Test
    public void deadMonsterDoesNotHurtHero() {
        addMonster(55, 2);
        hero.attack();
        world.update(0.1f);
        assertEquals(6, hero.getHp());
        assertFalse(hero.isInvincible());
    }

    @Test
    public void monsterTurnsToTheHeroItHits() {
        Monster monster = addMonster(55, 2);
        world.update(0.1f);
        assertEquals(Direction.LEFT, monster.getFacing());
        assertEquals(0, monster.getTimeSinceHit(), 0.01f);

        // Le héros est intouchable : pas de nouveau coup
        world.update(0.1f);
        assertEquals(0.1f, monster.getTimeSinceHit(), 0.01f);
    }

    @Test
    public void gameIsLostWhenHeroHasNoHpLeft() {
        addMonster(55, 6);
        world.update(0.1f);
        assertEquals(GameStatus.LOST, world.getStatus());
    }

    /** Ajoute à la hauteur du héros un monstre qui n'a qu'un point de vie. */
    private Monster addMonster(float x, int contactDamage) {
        Monster monster = new Monster("slime", null, x, 50, 12, 12, 1, 50, new ChaseMove(1), contactDamage);
        map.addEntity(monster);
        return monster;
    }
}
