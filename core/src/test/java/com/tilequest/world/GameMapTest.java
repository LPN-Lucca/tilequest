package com.tilequest.world;

import com.badlogic.gdx.math.Rectangle;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests des collisions avec les tuiles solides. */
public class GameMapTest {

    private GameMap map;

    /** Carte de 10 x 10 tuiles, avec un mur de 32 à 48 pixels en x et en y. */
    @Before
    public void setUp() {
        map = new GameMap("test", "Test", null, 10, 10, 16);
        map.setSolid(2, 2);
    }

    @Test
    public void emptyTileIsFree() {
        assertFalse(map.isSolid(new Rectangle(100, 100, 12, 12)));
    }

    @Test
    public void areaOnWallIsSolid() {
        assertTrue(map.isSolid(new Rectangle(34, 34, 12, 12)));
    }

    @Test
    public void areaOverlappingWallCornerIsSolid() {
        assertTrue(map.isSolid(new Rectangle(21, 21, 12, 12)));
    }

    @Test
    public void areaTouchingWallEdgeIsFree() {
        // Collée au mur, à gauche puis à droite
        assertFalse(map.isSolid(new Rectangle(20, 34, 12, 12)));
        assertFalse(map.isSolid(new Rectangle(48, 34, 12, 12)));
    }

    @Test
    public void wallIsDetectedInsideLargeArea() {
        assertTrue(map.isSolid(new Rectangle(0, 0, 80, 80)));
    }

    @Test
    public void outsideOfMapIsSolid() {
        assertTrue(map.isSolid(new Rectangle(-1, 80, 12, 12)));
        assertTrue(map.isSolid(new Rectangle(80, -1, 12, 12)));
        assertTrue(map.isSolid(new Rectangle(149, 80, 12, 12)));
        assertTrue(map.isSolid(new Rectangle(80, 149, 12, 12)));
    }
}
