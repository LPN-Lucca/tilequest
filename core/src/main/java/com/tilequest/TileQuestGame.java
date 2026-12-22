package com.tilequest;

import com.badlogic.gdx.Game;
import com.tilequest.controller.InputController;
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

        // Valeurs provisoires du héros : elles viendront de entities.json
        Hero hero = new Hero("hero", "sprites/hero.png", 0, 0, 12, 12, 6, 80);

        World world = new World(hero);
        world.enterMap(map, "start");
        input = new InputController(hero);
        setScreen(new GameScreen(world, mapLoader));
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
