package com.tilequest.world;

import com.tilequest.entity.Hero;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests de la partie en cours. */
public class WorldTest {

    private World world;

    @Before
    public void setUp() {
        world = new World(new Hero("hero", null, 0, 0, 12, 12, 6, 100));
    }

    @Test
    public void scoreStartsAtZeroThenAddsUp() {
        assertEquals(0, world.getScore());
        world.addScore(10);
        world.addScore(5);
        assertEquals(15, world.getScore());
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativePointsAreRejected() {
        world.addScore(-1);
    }
}
