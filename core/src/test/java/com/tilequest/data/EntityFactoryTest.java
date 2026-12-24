package com.tilequest.data;

import com.tilequest.entity.Creature;
import com.tilequest.entity.Entity;
import com.tilequest.entity.Hero;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/** Tests de la création des entités par la factory. */
public class EntityFactoryTest {

    private EntityFactory factory;

    /** Deux types du JSON, slime et skeleton, qui partagent le même kind. */
    @Before
    public void setUp() {
        factory = new EntityFactory(new EntityCatalog("{"
            + "\"slime\": { \"kind\": \"monster\", \"hp\": 2, \"speed\": 30 },"
            + "\"skeleton\": { \"kind\": \"monster\", \"hp\": 5, \"speed\": 45 },"
            + "\"ghost\": { \"kind\": \"unknown\" } }"));
        // N'importe quelle créature convient pour tester la factory
        factory.register("monster", (config, x, y) -> new Hero(config.getType(), null, x, y, 12, 12,
            config.getInt("hp"), config.getFloat("speed")));
    }

    @Test
    public void entityIsCreatedAtItsPosition() {
        Entity slime = factory.create("slime", 40, 60, Map.of());
        assertEquals("slime", slime.getType());
        assertEquals(40, slime.getBounds().x, 0.001f);
        assertEquals(60, slime.getBounds().y, 0.001f);
    }

    @Test
    public void severalTypesCanShareTheSameKind() {
        Creature slime = (Creature) factory.create("slime", 0, 0, Map.of());
        Creature skeleton = (Creature) factory.create("skeleton", 0, 0, Map.of());
        assertEquals(2, slime.getMaxHp());
        assertEquals(5, skeleton.getMaxHp());
        assertEquals("skeleton", skeleton.getType());
    }

    @Test
    public void tiledPropertiesReplaceJsonValues() {
        Creature slime = (Creature) factory.create("slime", 0, 0, Map.of("speed", "90"));
        assertEquals(90, slime.getSpeed(), 0.001f);
        assertEquals(2, slime.getMaxHp());
    }

    @Test
    public void replacedValuesOnlyChangeOneObject() {
        factory.create("slime", 0, 0, Map.of("speed", "90"));
        Creature otherSlime = (Creature) factory.create("slime", 0, 0, Map.of());
        assertEquals(30, otherSlime.getSpeed(), 0.001f);
    }

    @Test(expected = ContentException.class)
    public void unregisteredKindIsRejected() {
        factory.create("ghost", 0, 0, Map.of());
    }
}
