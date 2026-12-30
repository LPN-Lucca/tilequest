package com.tilequest;

import com.tilequest.data.ContentException;
import com.tilequest.data.EntityConfig;
import com.tilequest.data.EntityFactory;
import com.tilequest.entity.Boss;
import com.tilequest.entity.Hero;
import com.tilequest.entity.Item;
import com.tilequest.entity.Jar;
import com.tilequest.entity.Monster;
import com.tilequest.entity.Npc;
import com.tilequest.entity.Portal;
import com.tilequest.item.CoinEffect;
import com.tilequest.item.HealEffect;
import com.tilequest.item.ItemEffect;
import com.tilequest.item.VictoryEffect;
import com.tilequest.move.ChaseMove;
import com.tilequest.move.GuardMove;
import com.tilequest.move.MoveStrategy;
import com.tilequest.move.PatrolMove;
import com.tilequest.move.WanderMove;
import com.tilequest.world.Direction;

import java.util.List;

/** Enregistre dans la factory toutes les sortes d'entités du jeu. */
public class GameContent {

    /** Associe chaque kind de entities.json à la fonction qui le crée : une ligne par kind. */
    public static void registerAll(EntityFactory factory) {
        factory.register("hero", GameContent::createHero);
        factory.register("monster", GameContent::createMonster);
        factory.register("boss", GameContent::createBoss);
        factory.register("npc", GameContent::createNpc);
        factory.register("item", GameContent::createItem);
        factory.register("portal", GameContent::createPortal);
        factory.register("jar", GameContent::createJar);
    }

    /** Crée le héros avec ses valeurs de déplacement et de combat. */
    private static Hero createHero(EntityConfig config, float x, float y) {
        Hero hero = new Hero(config.getType(), config.getString("sprite"), x, y,
            config.getFloat("width"), config.getFloat("height"),
            config.getInt("hp"), config.getFloat("speed"));
        hero.setAttack(config.getInt("attackDamage"), config.getFloat("attackRange"),
            config.getFloat("attackCooldown"));
        hero.setThrow(config.getString("throwSprite"), config.getInt("throwDamage"), config.getFloat("throwSpeed"),
            config.getFloat("throwRange"), config.getFloat("throwCooldown"));
        hero.setDash(config.getFloat("dashSpeed"), config.getFloat("dashTime"), config.getFloat("dashCooldown"));
        hero.setInvincibleTime(config.getFloat("invincibleTime"));
        return hero;
    }

    /** Crée un monstre avec ses valeurs, son déplacement et ses valeurs de combat. */
    private static Monster createMonster(EntityConfig config, float x, float y) {
        Monster monster = new Monster(config.getType(), config.getString("sprite"), x, y,
            config.getFloat("width"), config.getFloat("height"),
            config.getInt("hp"), config.getFloat("speed"), createMove(config), config.getInt("damage"));
        monster.setRecoil(config.getInt("recoil"));
        monster.setPoints(config.getInt("points"));
        return monster;
    }

    /** Crée le boss : un monstre avec en plus les valeurs de sa rage. */
    private static Boss createBoss(EntityConfig config, float x, float y) {
        Boss boss = new Boss(config.getType(), config.getString("sprite"), x, y,
            config.getFloat("width"), config.getFloat("height"),
            config.getInt("hp"), config.getFloat("speed"), createMove(config), config.getInt("damage"));
        boss.setRecoil(config.getInt("recoil"));
        boss.setPoints(config.getInt("points"));
        boss.setRage(config.getInt("rageHp"), config.getString("rageSprite"), config.getFloat("rageSpeed"),
            new ChaseMove(config.getFloat("rageRange")));
        return boss;
    }

    /** Crée un personnage : ses répliques sont séparées par | dans la valeur "lines". */
    private static Npc createNpc(EntityConfig config, float x, float y) {
        return new Npc(config.getType(), config.getString("sprite"), x, y,
            config.getFloat("width"), config.getFloat("height"),
            List.of(config.getString("lines").split("\\|")), config.getFloat("talkRange"));
    }

    /** Crée un objet avec son effet. */
    private static Item createItem(EntityConfig config, float x, float y) {
        return new Item(config.getType(), config.getString("sprite"), x, y,
            config.getFloat("width"), config.getFloat("height"), createEffect(config));
    }

    /** Crée un portail : sa destination est donnée par les propriétés de l'objet dans Tiled. */
    private static Portal createPortal(EntityConfig config, float x, float y) {
        return new Portal(config.getType(), config.getString("sprite", null), x, y,
            config.getFloat("width"), config.getFloat("height"),
            config.getString("map"), config.getString("spawn"));
    }

    /** Crée un vase, avec l'image et la durée de ses morceaux. */
    private static Jar createJar(EntityConfig config, float x, float y) {
        return new Jar(config.getType(), config.getString("sprite"), x, y,
            config.getFloat("width"), config.getFloat("height"),
            config.getString("brokenSprite"), config.getFloat("brokenTime"));
    }

    /** Crée l'effet demandé par la valeur "effect". */
    private static ItemEffect createEffect(EntityConfig config) {
        String effect = config.getString("effect");
        switch (effect) {
            case "heal":
                return new HealEffect(config.getInt("amount"));
            case "coin":
                return new CoinEffect(config.getInt("points"));
            case "victory":
                return new VictoryEffect();
            default:
                throw new ContentException("L'effet " + effect + " du type " + config.getType() + " n'existe pas");
        }
    }

    /** Crée le déplacement demandé par la valeur "move". */
    private static MoveStrategy createMove(EntityConfig config) {
        String move = config.getString("move");
        switch (move) {
            case "wander":
                return new WanderMove(config.getFloat("stepTime"));
            case "chase":
                return new ChaseMove(config.getFloat("range"));
            case "guard":
                return new GuardMove(config.getFloat("range"));
            case "patrol":
                return new PatrolMove(readDirection(config), config.getFloat("distance"));
            default:
                throw new ContentException("Le déplacement " + move + " du type " + config.getType() + " n'existe pas");
        }
    }

    /** Lit la valeur "direction" : up, down, left ou right. */
    private static Direction readDirection(EntityConfig config) {
        String name = config.getString("direction");
        for (Direction direction : Direction.values()) {
            if (direction.name().equalsIgnoreCase(name)) {
                return direction;
            }
        }
        throw new ContentException("La direction " + name + " du type " + config.getType() + " n'existe pas");
    }
}
