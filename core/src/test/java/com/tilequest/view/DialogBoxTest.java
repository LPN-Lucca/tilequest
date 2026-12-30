package com.tilequest.view;

import com.tilequest.entity.Entity;
import com.tilequest.entity.Hero;
import com.tilequest.entity.Npc;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** Tests de la réplique affichée dans la boîte de dialogue. */
public class DialogBoxTest {

    private Hero hero;
    private World world;
    private List<Entity> entities;

    /** Héros placé à côté d'un personnage qui a deux répliques. */
    @Before
    public void setUp() {
        GameMap map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        map.addEntity(new Npc("villager", null, 60, 50, 12, 12, List.of("Bonjour !", "Au revoir !"), 24));
        entities = map.getEntities();
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void nothingToShowWhenNobodyTalks() {
        world.update(0.1f);
        assertNull(DialogBox.findLine(entities));
    }

    @Test
    public void showsEachLineThenCloses() {
        hero.setInteracting(true);
        world.update(0.1f);
        assertEquals("Bonjour !", DialogBox.findLine(entities));
        world.update(0.1f);
        assertEquals("Au revoir !", DialogBox.findLine(entities));
        world.update(0.1f);
        assertNull(DialogBox.findLine(entities));
    }
}
