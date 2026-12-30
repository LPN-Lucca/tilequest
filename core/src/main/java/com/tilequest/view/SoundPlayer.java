package com.tilequest.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.tilequest.world.GameListener;
import com.tilequest.world.GameMap;
import com.tilequest.world.GameStatus;

/** Joue les sons et la musique quand la partie prévient d'un événement (patron Observer). */
public class SoundPlayer implements GameListener {

    // Volume de la musique, entre 0 et 1, pour bien entendre les sons
    private static final float MUSIC_VOLUME = 0.4f;

    // Sons
    private final Sound hurtSound = Gdx.audio.newSound(Gdx.files.internal("sounds/hurt.wav"));
    private final Sound wonSound = Gdx.audio.newSound(Gdx.files.internal("sounds/won.wav"));
    private final Sound lostSound = Gdx.audio.newSound(Gdx.files.internal("sounds/lost.wav"));

    // Musique en cours, ou null
    private Music music;
    private String musicPath;

    @Override
    public void onHeroHurt() {
        hurtSound.play();
    }

    /** Joue la musique de la carte (propriété music dans Tiled), ou le silence si elle n'en a pas. */
    @Override
    public void onMapChanged(GameMap map) {
        if (!mustChangeMusic(musicPath, map.getMusic())) {
            return;
        }
        stopMusic();
        if (map.getMusic() != null) {
            musicPath = map.getMusic();
            music = Gdx.audio.newMusic(Gdx.files.internal(musicPath));
            music.setLooping(true);
            music.setVolume(MUSIC_VOLUME);
            music.play();
        }
    }

    @Override
    public void onGameEnded(GameStatus status) {
        stopMusic();
        if (status == GameStatus.WON) {
            wonSound.play();
        } else {
            lostSound.play();
        }
    }

    /** Indique s'il faut changer de musique : entre deux cartes qui ont la même, elle continue. */
    static boolean mustChangeMusic(String currentPath, String nextPath) {
        if (currentPath == null) {
            return nextPath != null;
        }
        return !currentPath.equals(nextPath);
    }

    /** Arrête la musique et la libère. */
    private void stopMusic() {
        if (music != null) {
            music.dispose();
            music = null;
            musicPath = null;
        }
    }

    /** Libère les sons et la musique. */
    public void dispose() {
        stopMusic();
        hurtSound.dispose();
        wonSound.dispose();
        lostSound.dispose();
    }
}
