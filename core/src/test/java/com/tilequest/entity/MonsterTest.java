package com.tilequest.entity;

import com.tilequest.GameContent;
import com.tilequest.data.ContentException;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/** Tests de la création des monstres à partir du JSON. */
public class MonsterTest {

    private EntityFactory factory;

    @Before
    public void setUp() {
        factory = new EntityFactory(new EntityCatalog("{ \"slime\": { \"kind\": \"monster\","
            + " \"sprite\": \"slime.png\", \"width\": 12, \"height\": 12, \"hp\": 2, \"speed\": 25, \"damage\": 1, \"recoil\": 10, \"points\": 10,"
            + " \"move\": \"wander\", \"stepTime\": 1.5 } }"));
        GameContent.registerAll(factory);
    }

    @Test
    public void monsterIsCreatedWithJsonValues() {
        Monster monster = (Monster) factory.create("slime", 5, 7, Map.of());
        assertEquals("slime", monster.getType());
        assertEquals(2, monster.getHp());
        assertEquals(25, monster.getSpeed(), 0.001f);
    }

    @Test
    public void tiledPropertiesReplaceJsonValues() {
        Monster monster = (Monster) factory.create("slime", 5, 7, Map.of("hp", "9", "move", "chase", "range", "50"));
        assertEquals(9, monster.getHp());
    }

    @Test(expected = ContentException.class)
    public void unknownMoveIsRefused() {
        factory.create("slime", 5, 7, Map.of("move", "fly"));
    }

    @Test(expected = ContentException.class)
    public void unknownDirectionIsRefused() {
        factory.create("slime", 5, 7, Map.of("move", "patrol", "direction", "north", "distance", "30"));
    }
}
