package game.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;

import java.awt.Point;

/**
 * Contrôleur de cible pour un joueur humain piloté à la souris (ou pointeur).
 *
 * <p>
 * L'UI met à jour une "cible désirée" via {@link #setDesiredTarget(Point)}.
 * À chaque tick, {@link #updateTarget(GameState, Player)} recopie cette cible
 * dans le joueur, après l'avoir contrainte aux limites de la carte.
 * </p>
 *
 * <p>
 * Le champ {@code desiredTarget} est {@code volatile} afin de permettre une mise à jour
 * depuis le thread JavaFX (événements souris) tout en étant lu par le thread de simulation
 * sans synchronisation lourde.
 * </p>
 */
public final class HumanPointerController implements TargetController {
    /** Dernière cible demandée par l'UI (coordonnées en tuiles). */
    private volatile Point desiredTarget = new Point(0,0);
    
    /**
     * Met à jour la cible désirée (généralement appelée par l'UI).
     *
     * @param p nouvelle cible demandée ; ignorée si {@code null}
     */
    public void setDesiredTarget(Point p) {
        if(p != null) {
            this.desiredTarget = new Point(p);
        }
    }

    /**
     * Contraint un point aux limites de la carte.
     *
     * @param p   point à contraindre
     * @param map carte courante
     * @return un point dans {@code [0..width-1] x [0..height-1]}
     */
    private static Point clampToMap(Point p, GameMap map) {
        int x = Math.max(0, Math.min(map.getWidth() - 1, p.x));
        int y = Math.max(0, Math.min(map.getHeight() - 1, p.y));
        return new Point(x, y);
    }

    /**
     * Applique la cible désirée au joueur, après contrainte aux limites de la carte.
     *
     * @param state  état courant du jeu (contient notamment la carte)
     * @param player joueur dont la cible doit être mise à jour
     */
    @Override
    public void updateTarget(GameState state, Player player) {
        GameMap map = state.getMap();
        Point t = clampToMap(desiredTarget, map);
        player.setTarget(t);
    }
}
