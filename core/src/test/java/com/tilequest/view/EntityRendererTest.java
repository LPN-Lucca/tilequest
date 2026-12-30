package com.tilequest.view;

import com.tilequest.entity.Hero;
import com.tilequest.entity.Npc;
import com.tilequest.world.Direction;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests du choix de l'image dans une planche de sprites. */
public class EntityRendererTest {

    @Test
    public void eachDirectionHasItsColumn() {
        assertEquals(0, EntityRenderer.chooseColumn(Direction.DOWN));
        assertEquals(1, EntityRenderer.chooseColumn(Direction.UP));
        assertEquals(2, EntityRenderer.chooseColumn(Direction.LEFT));
        assertEquals(3, EntityRenderer.chooseColumn(Direction.RIGHT));
    }

    @Test
    public void motionlessCreatureKeepsTheFirstFrame() {
        assertEquals(0, EntityRenderer.chooseRow(false, 0));
        assertEquals(0, EntityRenderer.chooseRow(false, 0.4f));
    }

    @Test
    public void walkingCreatureChangesFrameThenStartsAgain() {
        assertEquals(0, EntityRenderer.chooseRow(true, 0.1f));
        assertEquals(1, EntityRenderer.chooseRow(true, 0.2f));
        assertEquals(3, EntityRenderer.chooseRow(true, 0.5f));
        assertEquals(0, EntityRenderer.chooseRow(true, 0.7f));
    }

    @Test
    public void onlyAnInvincibleHeroBlinks() {
        assertFalse(EntityRenderer.isHidden(true, 0.05f));
        assertTrue(EntityRenderer.isHidden(true, 0.15f));
        assertFalse(EntityRenderer.isHidden(false, 0.15f));
    }

    @Test
    public void onlyASilentNpcHasABubble() {
        GameMap map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        Hero hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        World world = new World(hero);
        world.enterMap(map, "start");
        Npc npc = new Npc("villager", null, 60, 50, 12, 12, List.of("Bonjour !"), 24);

        assertTrue(EntityRenderer.hasBubble(npc));
        assertFalse(EntityRenderer.hasBubble(hero));

        // Il parle : la boîte de dialogue remplace la bulle
        hero.setInteracting(true);
        npc.update(0.1f, world);
        assertFalse(EntityRenderer.hasBubble(npc));
    }
}
