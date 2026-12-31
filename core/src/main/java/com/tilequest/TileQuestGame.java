package com.tilequest;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.tilequest.controller.InputController;
import com.tilequest.data.EntityCatalog;
import com.tilequest.data.EntityFactory;
import com.tilequest.data.MapLoader;
import com.tilequest.entity.Hero;
import com.tilequest.view.EndScreen;
import com.tilequest.view.GameScreen;
import com.tilequest.view.SoundPlayer;
import com.tilequest.view.TitleScreen;
import com.tilequest.world.GameMap;
import com.tilequest.world.GameStatus;
import com.tilequest.world.World;

import java.util.Map;

/** Point d'entrée du jeu : ouvre l'écran titre, puis crée la partie. */
public class TileQuestGame extends Game {

    // Durée maximale d'une image, en secondes
    private static final float MAX_DELTA = 0.05f;

    // Carte et point d'apparition au début de la partie
    private static final String START_MAP = "village";
    private static final String START_SPAWN = "start";

    private EntityFactory factory;
    private MapLoader mapLoader;
    private SoundPlayer soundPlayer;
    private World world;
    private InputController input;

    @Override
    public void create() {
        // Les valeurs des entités viennent de entities.json
        factory = new EntityFactory(new EntityCatalog(Gdx.files.internal("data/entities.json").readString("UTF-8")));
        GameContent.registerAll(factory);
        mapLoader = new MapLoader(factory);
        soundPlayer = new SoundPlayer();
        setScreen(new TitleScreen(this::startGame));
    }

    /** Crée une partie et remplace l'écran affiché par l'écran de jeu. */
    private void startGame() {
        // Cartes relues à chaque partie : les monstres et les objets reviennent
        mapLoader.dispose();
        mapLoader = new MapLoader(factory);
        GameMap map = mapLoader.load(START_MAP);

        // La position du héros est donnée ensuite par la carte
        Hero hero = (Hero) factory.create("hero", 0, 0, Map.of());

        world = new World(hero);
        // Avant d'entrer sur la carte, pour lancer sa musique
        world.addListener(soundPlayer);
        world.enterMap(map, START_SPAWN);
        input = new InputController(hero);
        changeScreen(new GameScreen(world, mapLoader));
    }

    /** Affiche le résultat de la partie. La touche Entrée en relance une. */
    private void endGame() {
        boolean won = world.getStatus() == GameStatus.WON;
        changeScreen(new EndScreen(won, world.getScore(), this::startGame));
        world = null;
    }

    /** Remplace l'écran affiché et libère l'ancien. */
    private void changeScreen(Screen newScreen) {
        Screen oldScreen = getScreen();
        setScreen(newScreen);
        oldScreen.dispose();
    }

    /** À chaque image : fait avancer la partie, puis laisse l'écran dessiner. */
    @Override
    public void render() {
        // Rien à faire avancer tant que la partie n'a pas commencé
        if (world != null) {
            updateGame();
        }
        super.render();
    }

    /** Lit le clavier, fait avancer la partie, puis change de carte ou termine si besoin. */
    private void updateGame() {
        input.update();
        // Si le jeu se fige un instant, personne ne doit sauter par-dessus un mur
        world.update(Math.min(Gdx.graphics.getDeltaTime(), MAX_DELTA));
        if (world.getStatus() != GameStatus.PLAYING) {
            endGame();
        } else if (world.getNextMapId() != null) {
            changeMap();
        }
    }

    /** Charge la carte demandée par un portail et y place le héros. */
    private void changeMap() {
        GameMap map = mapLoader.load(world.getNextMapId());
        world.enterMap(map, world.getNextSpawn());
    }

    @Override
    public void dispose() {
        getScreen().dispose();
        mapLoader.dispose();
        soundPlayer.dispose();
    }
}
