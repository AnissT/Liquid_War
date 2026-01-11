package game.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;

import java.awt.Point;

/**
 * IA "facile" dont la cible est fixe.
 *
 * <p>
 * À chaque tick, cette IA place la cible du joueur au centre de la carte
 * ({@code (width/2, height/2)}). Elle ne tient pas compte des ennemis ni
 * des obstacles : c'est un comportement volontairement basique.
 * </p>
 */
public final class FixedTargetAI implements TargetController {
    /**
     * Met à jour la cible du joueur contrôlé par cette IA.
     *
     * <p>
     * La cible est définie au centre de la carte courante.
     * </p>
     *
     * @param state  état courant du jeu (contient notamment la carte)
     * @param player joueur dont la cible doit être mise à jour
     */
    @Override
    public void updateTarget(GameState state, Player player) {
        GameMap map = state.getMap();
        player.setTarget(new Point(map.getWidth()/2, map.getHeight()/2));
    }
}
