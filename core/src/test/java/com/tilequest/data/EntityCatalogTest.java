package com.tilequest.data;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests de la lecture de entities.json. */
public class EntityCatalogTest {

    private EntityConfig slime;

    /** Lit un petit catalogue qui contient un seul type. */
    @Before
    public void setUp() {
        String json = "{ \"slime\": { \"sprite\": \"slime.png\", \"hp\": 3, \"speed\": 22.5 } }";
        slime = new EntityCatalog(json).get("slime");
    }

    @Test
    public void valuesAreReadFromJson() {
        assertEquals("slime", slime.getType());
        assertEquals("slime.png", slime.getString("sprite"));
        assertEquals(3, slime.getInt("hp"));
        assertEquals(22.5f, slime.getFloat("speed"), 0.001f);
    }

    @Test
    public void integerCanBeReadAsFloat() {
        assertEquals(3f, slime.getFloat("hp"), 0.001f);
    }

    @Test
    public void defaultValueIsUsedWhenValueIsMissing() {
        assertEquals("aucune", slime.getString("music", "aucune"));
        assertEquals("slime.png", slime.getString("sprite", "autre.png"));
    }

    @Test(expected = ContentException.class)
    public void missingValueIsRejected() {
        slime.getInt("damage");
    }

    @Test(expected = ContentException.class)
    public void textIsNotANumber() {
        slime.getInt("sprite");
    }

    @Test(expected = ContentException.class)
    public void unknownTypeIsRejected() {
        new EntityCatalog("{}").get("dragon");
    }

    @Test(expected = ContentException.class)
    public void malformedJsonIsRejected() {
        new EntityCatalog("{ \"slime\": ");
    }
}
