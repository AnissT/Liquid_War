package game.logic;

import game.controller.TargetController;
import game.model.GameMap;
import game.model.Player;
import game.model.TeamColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Représente l'état courant d'une partie.
 * <p>
 * Cette classe regroupe les éléments nécessaires à la simulation :
 * </p>
 * <ul>
 *   <li>la carte ({@link GameMap});</li>
 *   <li>les joueurs ({@link Player});</li>
 *   <li>les contrôleurs de cible (humains / IA) associés à chaque {@link TeamColor};</li>
 *   <li>un compteur de ticks, c'est-à-dire le nombre de mises à jour logiques déjà effectuées.</li>
 * </ul>
 *
 * <p>
 * Les collections {@code players} et {@code controllers} sont copiées afin d'éviter toute modification
 * structurelle externe après construction. En revanche, les objets qu'elles contiennent peuvent évoluer
 * pendant la simulation (cibles, positions des particules, énergie, etc.).
 * </p>
 */
public final class GameState {
    private final GameMap map;
    private final List<Player> players;
    private final Map<TeamColor, TargetController> controllers;
    private long tick;

    /**
     * Construit un nouvel état de jeu.
     *
     * @param map         la carte de la partie
     * @param players     la liste des joueurs
     * @param controllers le mapping équipe -> contrôleur de cible
     * @param tick        la valeur initiale du compteur de ticks
     */
    public GameState(GameMap map, List<Player> players, Map<TeamColor, TargetController> controllers, long tick) {
        this.map = map;
        this.players = List.copyOf(players);
        this.controllers = Map.copyOf(controllers);
        this.tick = 0;
    }

    /**
     * Retourne la carte associée à la partie.
     *
     * @return la carte du jeu
     */
    public GameMap getMap() {
        return map;
    }

    /**
     * Retourne la liste des joueurs.
     * <p>
     * La liste retournée est immuable , mais les objets {@link Player} qu'elle contient peuvent être modifiés par la simulation.
     * </p>
     *
     * @return une liste immuable des joueurs
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Retourne le mapping équipe -> contrôleur de cible.
     *
     * @return un mapping immuable des contrôleurs
     */
    public Map<TeamColor, TargetController> getControllers() {
        return controllers;
    }

     /**
     * Retourne le compteur de ticks.
     *
     * @return le nombre de ticks déjà exécutés
     */
    public long getTick() {
        return tick;
    }

    /**
     * Incrémente le compteur de ticks de 1.
     */
    public void incrementTick() {
        tick++;
    }


        /**
     * Détermine le joueur vainqueur de la partie.
     *
     * <p>Un joueur est déclaré vainqueur s'il est le seul à posséder
     * encore des particules sur la carte.</p>
     *
     * <p>Si plusieurs joueurs possèdent encore des particules,
     * ou si aucun joueur n'en possède, la partie continue.</p>
     *
     * @return la {@link TeamColor} du joueur vainqueur,
     *         ou {@code null} s'il n'y a pas encore de vainqueur
     */
    public TeamColor getWinner() {
    TeamColor winner = null;

    for (var player : players) {
            if (!player.getTeam().isEmpty()) {
                if (winner != null) {
                    return null; // plus d’un joueur encore en jeu
                }
                winner = player.getTeamColor();
            }
        }
        return winner; // null si aucun ou plusieurs
    }

}
