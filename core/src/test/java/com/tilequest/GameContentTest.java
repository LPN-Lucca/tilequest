package com.tilequest;

import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.entity.Hero;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/** Tests des sortes d'entités enregistrées dans la factory. */
public class GameContentTest {

    @Test
    public void heroIsCreatedWithJsonValues() {
        EntityFactory factory = new EntityFactory(new EntityCatalog("{ \"hero\": { \"kind\": \"hero\","
            + " \"sprite\": \"hero.png\", \"width\": 12, \"height\": 14, \"hp\": 6, \"speed\": 80,"
            + " \"attackDamage\": 1, \"attackRange\": 14, \"attackCooldown\": 0.4,"
            + " \"invincibleTime\": 1, \"throwSprite\": \"shuriken.png\", \"throwDamage\": 3,"
            + " \"throwSpeed\": 160, \"throwRange\": 160, \"throwCooldown\": 20,"
            + " \"dashSpeed\": 240, \"dashTime\": 0.15, \"dashCooldown\": 1.5 } }"));
        GameContent.registerAll(factory);

        Hero hero = (Hero) factory.create("hero", 5, 7, Map.of());
        assertEquals("hero.png", hero.getSprite());
        assertEquals(12, hero.getBounds().width, 0.001f);
        assertEquals(14, hero.getBounds().height, 0.001f);
        assertEquals(6, hero.getHp());
        assertEquals(80, hero.getSpeed(), 0.001f);
    }
}
