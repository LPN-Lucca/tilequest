package com.tilequest.data;

/** Erreur dans le contenu du jeu (entities.json ou carte Tiled) : le message dit quoi corriger. */
public class ContentException extends RuntimeException {

    /** Crée l'erreur avec son message. */
    public ContentException(String message) {
        super(message);
    }

    /** Crée l'erreur avec son message et l'erreur d'origine. */
    public ContentException(String message, Throwable cause) {
        super(message, cause);
    }
}
