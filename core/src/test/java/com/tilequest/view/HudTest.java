package com.tilequest.view;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests du calcul des cœurs affichés. */
public class HudTest {

    @Test
    public void oneHeartForTwoHealthPoints() {
        assertEquals(3, Hud.countHearts(6));
        assertEquals(3, Hud.countHearts(5));
    }

    @Test
    public void allHeartsAreFullWithFullHealth() {
        assertEquals(Hud.FULL, Hud.chooseHeart(6, 0));
        assertEquals(Hud.FULL, Hud.chooseHeart(6, 1));
        assertEquals(Hud.FULL, Hud.chooseHeart(6, 2));
    }

    @Test
    public void oddHealthShowsHalfHeart() {
        assertEquals(Hud.FULL, Hud.chooseHeart(3, 0));
        assertEquals(Hud.HALF, Hud.chooseHeart(3, 1));
        assertEquals(Hud.EMPTY, Hud.chooseHeart(3, 2));
    }

    @Test
    public void allHeartsAreEmptyWithoutHealth() {
        assertEquals(Hud.EMPTY, Hud.chooseHeart(0, 0));
        assertEquals(Hud.EMPTY, Hud.chooseHeart(0, 2));
    }
}
