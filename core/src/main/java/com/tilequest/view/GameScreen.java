package com.tilequest.view;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.tilequest.data.MapLoader;
import com.tilequest.entity.Entity;
import com.tilequest.world.GameListener;
import com.tilequest.world.GameMap;
import com.tilequest.world.World;

import java.util.HashMap;
import java.util.Map;

/**
 * L'écran de jeu : fait avancer la partie et dessine la carte et les entités.
 * Il écoute la partie pour changer de carte (patron Observer).
 */
public class GameScreen extends ScreenAdapter implements GameListener {

    // Taille de la zone visible, en pixels de la carte (la fenêtre est agrandie)
    private static final float VIEW_WIDTH = 320;
    private static final float VIEW_HEIGHT = 180;

    // Taille d'une image dans les planches de sprites
    private static final int FRAME_SIZE = 16;

    // Durée maximale d'une image, en secondes
    private static final float MAX_DELTA = 0.05f;

    // Modèle
    private final World world;
    private final MapLoader mapLoader;

    // Affichage
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final Map<String, Texture> textures = new HashMap<>();

    /** Crée l'écran de jeu pour une partie. */
    public GameScreen(World world, MapLoader mapLoader) {
        this.world = world;
        this.mapLoader = mapLoader;
        mapRenderer = new OrthogonalTiledMapRenderer(mapLoader.getTiledMap(world.getMap().getId()));
        world.addListener(this);
    }

    /** Dessine la nouvelle carte à partir de maintenant. */
    @Override
    public void onMapChanged(GameMap map) {
        mapRenderer.setMap(mapLoader.getTiledMap(map.getId()));
    }

    @Override
    public void render(float delta) {
        // Si le jeu se fige un instant, personne ne doit sauter par-dessus un mur
        world.update(Math.min(delta, MAX_DELTA));
        if (world.getNextMapId() != null) {
            changeMap();
        }

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        followHero();

        // Carte
        mapRenderer.setView(camera);
        mapRenderer.render();

        // Entités, puis le héros par-dessus
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entity entity : world.getMap().getEntities()) {
            drawEntity(entity);
        }
        drawEntity(world.getHero());
        batch.end();
    }

    /** Charge la carte demandée par un portail et y place le héros. */
    private void changeMap() {
        GameMap map = mapLoader.load(world.getNextMapId());
        world.enterMap(map, world.getNextSpawn());
    }

    /** Centre la caméra sur le héros, sans montrer ce qui est hors de la carte. */
    private void followHero() {
        GameMap map = world.getMap();
        Vector2 center = world.getHero().getBounds().getCenter(new Vector2());
        camera.position.x = cameraPosition(center.x, VIEW_WIDTH, map.getWidth());
        camera.position.y = cameraPosition(center.y, VIEW_HEIGHT, map.getHeight());
        camera.update();
    }

    /** Calcule la position de la caméra sur un axe, à partir de celle du héros. */
    static float cameraPosition(float heroPosition, float viewSize, float mapSize) {
        // Carte plus petite que l'écran : on la centre
        if (mapSize < viewSize) {
            return mapSize / 2;
        }
        return MathUtils.clamp(heroPosition, viewSize / 2, mapSize - viewSize / 2);
    }

    /** Dessine la première image du sprite, centrée sur la largeur de l'entité et posée en bas. */
    private void drawEntity(Entity entity) {
        if (entity.getSprite() == null) {
            return;
        }
        Texture texture = textures.get(entity.getSprite());
        if (texture == null) {
            texture = new Texture(entity.getSprite());
            textures.put(entity.getSprite(), texture);
        }
        Rectangle bounds = entity.getBounds();
        float x = bounds.x + (bounds.width - FRAME_SIZE) / 2;
        batch.draw(texture, x, bounds.y, 0, 0, FRAME_SIZE, FRAME_SIZE);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void dispose() {
        batch.dispose();
        mapRenderer.dispose();
        for (Texture texture : textures.values()) {
            texture.dispose();
        }
    }
}
