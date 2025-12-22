package game.logic;

import game.model.*;

import java.awt.Point;
import java.util.*;


/**
 * Applique un mise à jour à la logique du jeu : déplacement + interactions (attaque, transfert, conversion).
 * Le gradient est calculé une fois par joueur au début de la mise à jour.
 */
public final class GameStep {
    /**
     * Exécute un tick complet : calcule les gradients pour chaque joueur puis fait agir chaque particule.
     * @param map la carte
     * @param players les joueurs
     */
    public void step(GameMap map, List<Player> players) {
        Map<TeamColor, int[][]> gradients = new HashMap<>();
        Map<TeamColor, Player> byColor = new HashMap<>();
        for (Player p : players) {
            if (p.getTeamColor() == null) {
                throw new IllegalArgumentException("Team du player non initialisé");
            }
            byColor.put(p.getTeamColor(), p);
            gradients.put(p.getTeamColor(), GradientCalculator.calculateGradient(map, p));
        }
        List<Particule> all = new ArrayList<>();
        for (Player p : players) {
            all.addAll(p.getTeam());
        }
        // Ordre déterministe pour des tests stables
        all.sort(Comparator
                .comparingInt((Particule pa) -> pa.getCurrentPosition().y)
                .thenComparingInt(pa -> pa.getCurrentPosition().x)
                .thenComparing(pa -> String.valueOf(pa.getTeam())));
        for (Particule particule : all) {
            Player owner = byColor.get(particule.getTeam());
            int[][] grad = gradients.get(particule.getTeam());
            if (owner == null || grad == null) {
                continue;
            }
            actOne(map, owner, byColor, particule, grad);
        }
    }


    private void actOne(GameMap map, Player owner, Map<TeamColor, Player> byColor, Particule p, int[][] grad) {
    }
}