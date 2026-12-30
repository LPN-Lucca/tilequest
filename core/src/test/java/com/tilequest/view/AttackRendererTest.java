package com.tilequest.view;

import com.tilequest.world.Direction;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** Tests du choix de l'angle et de l'image du coup de sabre. */
public class AttackRendererTest {

    @Test
    public void swordTurnsWithTheHero() {
        assertEquals(0, AttackRenderer.chooseAngle(Direction.RIGHT), 0.01f);
        assertEquals(90, AttackRenderer.chooseAngle(Direction.UP), 0.01f);
        assertEquals(180, AttackRenderer.chooseAngle(Direction.LEFT), 0.01f);
        assertEquals(270, AttackRenderer.chooseAngle(Direction.DOWN), 0.01f);
    }

    @Test
    public void slashFollowsTheAttack() {
        assertEquals(0, AttackRenderer.chooseFrame(0));
        assertEquals(2, AttackRenderer.chooseFrame(0.5f));
        assertEquals(3, AttackRenderer.chooseFrame(0.9f));
        assertEquals(3, AttackRenderer.chooseFrame(1));
    }
}
