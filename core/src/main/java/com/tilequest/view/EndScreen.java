package com.tilequest.view;

/** L'écran de fin : dit si la partie est gagnée ou perdue et affiche le score. */
public class EndScreen extends MenuScreen {

    // Résultat de la partie
    private final boolean won;
    private final int score;

    /** Crée l'écran de fin avec le résultat et l'action qui relance une partie. */
    public EndScreen(boolean won, int score, Runnable onRestart) {
        super(onRestart);
        this.won = won;
        this.score = score;
    }

    @Override
    protected void drawTexts() {
        drawCentered(won ? "Gagné !" : "Perdu...", 260, 4);
        drawCentered("Score : " + score, 170, 2);
        drawCentered("Appuie sur Entrée pour rejouer", 100, 1);
    }
}
