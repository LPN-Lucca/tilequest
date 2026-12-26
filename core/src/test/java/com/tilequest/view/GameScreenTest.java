package com.tilequest.view;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests de la position de la caméra, avec un écran de 320 pixels. */
public class GameScreenTest {

    private static final float DELTA = 0.001f;

    @Test
    public void cameraFollowsHeroInTheMiddleOfTheMap() {
        assertEquals(400, GameScreen.cameraPosition(400, 320, 800), DELTA);
    }

    @Test
    public void cameraStopsAtTheEdgesOfTheMap() {
        assertEquals(160, GameScreen.cameraPosition(10, 320, 800), DELTA);
        assertEquals(640, GameScreen.cameraPosition(790, 320, 800), DELTA);
    }

    @Test
    public void smallMapIsCentered() {
        assertEquals(100, GameScreen.cameraPosition(20, 320, 200), DELTA);
    }
}
