package game.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;
import javafx.scene.input.KeyCode;

import java.awt.Point;

/**
 * Contrôleur de cible pour un joueur humain au clavier.
 *
 * <p>
 * Ce contrôleur maintient une cible interne (un {@link Point}) qui est déplacée
 * en continu tant que certaines touches sont maintenues enfoncées.
 * Les directions supportées sont :
 * <ul>
 *   <li>Flèches (↑ ↓ ← →)</li>
 *   <li>WASD (W S A D)</li>
 * </ul>
 * </p>
 *
 * <p>
 * À chaque tick (via {@link #updateTarget(GameState, Player)}), la cible est déplacée
 * selon les touches actives, puis contrainte aux limites de la carte (clamp).
 * Enfin, la cible du {@link Player} est mise à jour avec une copie du point.
 * </p>
 */
public final class KeyboardTargetController implements TargetController {
    /** Position cible courante (en tuiles). */
    private final Point target = new Point(0,0);

    /** État des touches maintenues. */
    private boolean up, down, left, right;

    /**
     * Vitesse de déplacement (en cases par tick).
     * <p>Une valeur de 2 signifie : déplacement de 2 tuiles à chaque tick, par direction.</p>
     */
    private int speed = 2;

    /**
     * Définit la vitesse de déplacement.
     *
     * @param speed vitesse en cases par tick (minimum 1)
     */
    public void setSpeed(int speed) {
        this.speed = Math.max(1, speed);
    }

    /**
     * Indique au contrôleur qu'une touche vient d'être pressée.
     * <p>
     * Met à jour les flags internes, utilisés ensuite pendant {@link #updateTarget(GameState, Player)}.
     * </p>
     *
     * @param code touche pressée
     */
    public void keyDown(KeyCode code) {
        switch (code) {
            case UP, W -> up = true;
            case DOWN, S -> down = true;
            case LEFT, A -> left = true;
            case RIGHT, D -> right = true;
        }
    }

    /**
     * Indique au contrôleur qu'une touche vient d'être relâchée.
     *
     * @param code touche relâchée
     */
    public void keyUp(KeyCode code) {
        switch (code) {
            case UP, W -> up = false;
            case DOWN, S -> down = false;
            case LEFT, A -> left = false;
            case RIGHT, D -> right = false;
        }
    }

    /**
     * Force la cible interne à une position donnée.
     * <p>
     * Utile au démarrage pour synchroniser la cible interne avec la cible du joueur
     * initialisée par la logique ({@code GameFactory}).
     * </p>
     *
     * @param p nouvelle position cible (ignorée si {@code null})
     */
    public void setTarget(Point p) {
        if (p != null) {
            target.x = p.x;
            target.y = p.y;
        }
    }

    /**
     * Déplace la cible interne d'un delta.
     *
     * @param dx delta horizontal (en tuiles)
     * @param dy delta vertical (en tuiles)
     */
    public void move(int dx, int dy) {
        target.translate(dx, dy);
    }

     /**
     * Met à jour la cible du joueur en fonction des touches actuellement maintenues.
     *
     * <p>
     * Étapes :
     * <ol>
     *   <li>Calcule le vecteur directionnel à partir des flags (haut/bas/gauche/droite).</li>
     *   <li>Déplace la cible interne à la vitesse {@link #speed}.</li>
     *   <li>Contraint la cible aux bornes de la carte.</li>
     *   <li>Applique la cible au joueur (copie défensive du {@link Point}).</li>
     * </ol>
     * </p>
     *
     * @param state  état courant du jeu (pour récupérer la taille de la carte)
     * @param player joueur dont la cible est mise à jour
     */
    @Override
    public void updateTarget(GameState state, Player player) {
        int dx = 0, dy = 0;
        if (left) {
            dx--;
        }
        if (right) {
            dx++;
        }
        if (up) {
            dy--;
        }
        if (down) {
            dy++;
        }
        if (dx != 0 || dy != 0) {
            target.translate(dx * speed, dy * speed);
        }
        GameMap map = state.getMap();
        if (target.x < 0) {
            target.x = 0;
        }
        if (target.y < 0) {
            target.y = 0;
        }
        if (target.x >= map.getWidth()) {
            target.x = map.getWidth() - 1;
        }
        if (target.y >= map.getHeight()) {
            target.y = map.getHeight() - 1;
        }
        player.setTarget(new Point(target));
    }
}
