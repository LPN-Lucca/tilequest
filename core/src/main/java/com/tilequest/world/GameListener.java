package com.tilequest.world;

/**
 * Prévenu par World quand il se passe quelque chose dans la partie. Applique le patron Observer.
 * Les méthodes ne font rien par défaut : on redéfinit seulement celles dont on a besoin.
 */
public interface GameListener {

    /** Le héros vient de perdre de la vie. */
    default void onHeroHurt() {
    }

    /** Le héros vient d'arriver sur une carte. */
    default void onMapChanged(GameMap map) {
    }

    /** La partie vient de finir, perdue ou gagnée. */
    default void onGameEnded(GameStatus status) {
    }
}
