package game.controller;

import game.logic.GameState;
import game.model.Player;

/**
 * Contrôleur de cible d'un joueur.
 *
 * <p>
 * Un {@code TargetController} décide comment mettre à jour la cible ({@code target}) d'un joueur :
 * </p>
 * <ul>
 *   <li>contrôle humain (souris, clavier) ;</li>
 *   <li>contrôle automatisé (IA) selon une stratégie.</li>
 * </ul>
 *
 * <p>
 * Cette interface ne gère pas l'affichage (UI).
 * Elle est appelée à chaque tick par la boucle de jeu (ex: {@code GameLoop.tick}).
 * </p>
 */
public interface TargetController {
    /**
     * Met à jour la cible du joueur pour le tick courant.
     *
     * <p>
     * Cette méthode peut consulter {@code gameState} (carte, tick courant, positions des particules, etc.)
     * afin de choisir une nouvelle cible. Elle modifie typiquement la cible du joueur en appelant
     * {@code player.setTarget(...)}.
     * </p>
     *
     * @param gameState état courant du jeu
     * @param player    joueur dont la cible doit être mise à jour
     */
    void updateTarget(GameState gameState, Player player);
}