package com.tilequest;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.tilequest.controller.InputController;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityConfig;
import com.tilequest.data.MapLoader;
import com.tilequest.entity.Hero;
import com.tilequest.view.GameScreen;
import com.tilequest.view.TitleScreen;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;

/** Point d'entrée du jeu : ouvre l'écran titre, puis crée la partie. */
public class TileQuestGame extends Game {

    private MapLoader mapLoader;
    private InputController input;

    @Override
    public void create() {
        mapLoader = new MapLoader();
        setScreen(new TitleScreen(this::startGame));
    }

    /** Crée une partie et remplace l'écran affiché par l'écran de jeu. */
    private void startGame() {
        GameMap map = mapLoader.load("test");

        // Les valeurs du héros viennent de entities.json
        EntityCatalog catalog = new EntityCatalog(Gdx.files.internal("data/entities.json").readString("UTF-8"));
        Hero hero = createHero(catalog.get("hero"));

        World world = new World(hero);
        world.enterMap(map, "start");
        input = new InputController(hero);

        Screen oldScreen = getScreen();
        setScreen(new GameScreen(world, mapLoader));
        oldScreen.dispose();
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
        // Pas de héros à diriger tant que la partie n'a pas commencé
        if (input != null) {
            input.update();
        }
        super.render();
    }

    @Override
    public void dispose() {
        getScreen().dispose();
        mapLoader.dispose();
    }
}
