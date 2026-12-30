package com.tilequest.view;

/** L'écran titre, affiché au lancement du jeu. */
public class TitleScreen extends MenuScreen {

    /** Crée l'écran titre avec l'action qui lance la partie. */
    public TitleScreen(Runnable onStart) {
        super(onStart);
    }

    @Override
    protected void drawTexts() {
        drawCentered("TileQuest", 260, 4);
        drawCentered("Appuie sur Entrée pour jouer", 140, 1);
        drawCentered("Déplacement : flèches ou ZQSD", 100, 1);
        drawCentered("Frapper : Espace     Shuriken : F", 70, 1);
        drawCentered("Dash : C     Parler : E", 40, 1);
    }
}
