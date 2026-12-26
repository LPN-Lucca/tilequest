package com.tilequest;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.tilequest.controller.InputController;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.data.MapLoader;
import com.tilequest.entity.Hero;
import com.tilequest.view.GameScreen;
import com.tilequest.view.TitleScreen;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;

import java.util.Map;

/** Point d'entrée du jeu : ouvre l'écran titre, puis crée la partie. */
public class TileQuestGame extends Game {

    private EntityFactory factory;
    private MapLoader mapLoader;
    private InputController input;

    @Override
    public void create() {
        // Les valeurs des entités viennent de entities.json
        factory = new EntityFactory(new EntityCatalog(Gdx.files.internal("data/entities.json").readString("UTF-8")));
        GameContent.registerAll(factory);
        mapLoader = new MapLoader(factory);
        setScreen(new TitleScreen(this::startGame));
    }

    /** Crée une partie et remplace l'écran affiché par l'écran de jeu. */
    private void startGame() {
        GameMap map = mapLoader.load("village");

        // La position du héros est donnée ensuite par la carte
        Hero hero = (Hero) factory.create("hero", 0, 0, Map.of());

        World world = new World(hero);
        world.enterMap(map, "start");
        input = new InputController(hero);

        Screen oldScreen = getScreen();
        setScreen(new GameScreen(world, mapLoader));
        oldScreen.dispose();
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
