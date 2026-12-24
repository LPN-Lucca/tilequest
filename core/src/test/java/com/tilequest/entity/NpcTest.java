package com.tilequest.entity;

import com.tilequest.GameContent;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

/** Tests des conversations avec les personnages. */
public class NpcTest {

    private Hero hero;
    private Npc npc;
    private World world;

    /** Le héros est à 20 pixels d'un personnage qui a deux répliques. */
    @Before
    public void setUp() {
        GameMap map = new GameMap("test", "Test", null, 10, 10, 16);
        map.addSpawn("start", 50, 50);
        npc = new Npc("villager", null, 70, 50, 12, 12, List.of("Bonjour", "Au revoir"), 24);
        map.addEntity(npc);
        hero = new Hero("hero", null, 0, 0, 12, 12, 6, 100);
        world = new World(hero);
        world.enterMap(map, "start");
    }

    @Test
    public void npcIsSilentWhenHeroDoesNotTalk() {
        world.update(0.1f);
        assertFalse(npc.isTalking());
        assertNull(npc.getCurrentLine());
    }

    @Test
    public void npcSaysItsLinesInOrder() {
        talk();
        assertEquals("Bonjour", npc.getCurrentLine());
        talk();
        assertEquals("Au revoir", npc.getCurrentLine());
        talk();
        assertFalse(npc.isTalking());
    }

    @Test
    public void lineStaysUntilHeroTalksAgain() {
        talk();
        hero.setInteracting(false);
        world.update(0.1f);
        assertEquals("Bonjour", npc.getCurrentLine());
    }

    @Test
    public void farHeroCannotTalk() {
        hero.setPosition(10, 50);
        talk();
        assertFalse(npc.isTalking());
    }

    @Test
    public void conversationStopsWhenHeroLeaves() {
        talk();
        hero.setPosition(10, 50);
        hero.setInteracting(false);
        world.update(0.1f);
        assertFalse(npc.isTalking());
    }

    @Test
    public void npcIsCreatedWithJsonValues() {
        EntityFactory factory = new EntityFactory(new EntityCatalog("{ \"villager\": { \"kind\": \"npc\","
            + " \"sprite\": \"villager.png\", \"width\": 12, \"height\": 12, \"talkRange\": 24,"
            + " \"lines\": \"Salut|Bonne chance\" } }"));
        GameContent.registerAll(factory);
        npc = (Npc) factory.create("villager", 70, 50, Map.of());
        world.getMap().addEntity(npc);

        talk();
        assertEquals("Salut", npc.getCurrentLine());
        talk();
        assertEquals("Bonne chance", npc.getCurrentLine());
    }

    /** Le héros appuie sur la touche pour parler. */
    private void talk() {
        hero.setInteracting(true);
        world.update(0.1f);
    }
}
