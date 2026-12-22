package com.tilequest;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.tilequest.controller.InputController;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityConfig;
import com.tilequest.data.MapLoader;
import com.tilequest.entity.Hero;
import com.tilequest.view.GameScreen;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;

/** Point d'entrée du jeu : crée la partie et ouvre l'écran de jeu. */
public class TileQuestGame extends Game {

    private MapLoader mapLoader;
    private InputController input;

    @Override
    public void create() {
        mapLoader = new MapLoader();
        GameMap map = mapLoader.load("test");

        // Les valeurs du héros viennent de entities.json
        EntityCatalog catalog = new EntityCatalog(Gdx.files.internal("data/entities.json").readString("UTF-8"));
        Hero hero = createHero(catalog.get("hero"));

        World world = new World(hero);
        world.enterMap(map, "start");
        input = new InputController(hero);
        setScreen(new GameScreen(world, mapLoader));
    }

    /** Crée le héros avec ses valeurs. Sa position est donnée ensuite par la carte. */
    private Hero createHero(EntityConfig config) {
        return new Hero(config.getType(), config.getString("sprite"), 0, 0,
            config.getFloat("width"), config.getFloat("height"),
            config.getInt("hp"), config.getFloat("speed"));
    }

    /** À chaque image : lit le clavier, puis l'écran fait avancer et dessine la partie. */
    @Override
    public void render() {
        input.update();
        super.render();
    }

    @Override
    public void dispose() {
        getScreen().dispose();
        mapLoader.dispose();
    }
}
