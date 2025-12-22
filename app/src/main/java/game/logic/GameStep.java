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
        Point pos = p.getCurrentPosition();
        if (!map.isInsideMap(pos)) {
            return;
        }
        Tile current = map.getTileAt(pos);
        int curG = grad[pos.y][pos.x];
        List<Tile> neighbors = map.getNeighbors(pos); // ordre : droite, gauche, bas, haut
        int minG = Integer.MAX_VALUE;
        for (Tile t : neighbors) {
            if (!t.isNotWall()) {
                continue;
            }
            Point tp = t.getPosition();
            int g = grad[tp.y][tp.x];
            if (g < minG) {
                minG = g;
            }
        }
        if (minG == Integer.MAX_VALUE) return;
        // principale libre
        for (Tile t : neighbors) {
            if (isPrincipal(t, grad, minG) && t.isEmpty()) {
                move(p, current, t);
                return;
            }
        }

        // bonne libre
        for (Tile t : neighbors) {
            if (isGood(t, grad, curG) && t.isEmpty()) {
                move(p, current, t);
                return;
            }
        }

        // acceptable libre
        for (Tile t : neighbors) {
            if (isAcceptable(t, grad, curG) && t.isEmpty()) {
                move(p, current, t);
                return;
            }
        }

        // principale ennemie -> attaque
        for (Tile t : neighbors) {
            if (isPrincipal(t, grad, minG) && isEnemy(t, owner)) {
                attack(byColor, owner, p, t.getOccupant());
                return;
            }
        }

        // bonne ennemie -> attaque
        for (Tile t : neighbors) {
            if (isGood(t, grad, curG) && isEnemy(t, owner)) {
                attack(byColor, owner, p, t.getOccupant());
                return;
            }
        }

        // principale alliée -> transfert
        for (Tile t : neighbors) {
            if (isPrincipal(t, grad, minG) && isAlly(t, owner)) {
                transfer(p, t.getOccupant());
                return; // optionnel, mais logique (une seule action par tick)
            }
        }
    }

    private boolean isPrincipal(Tile t, int[][] grad, int minG) {
        if (!t.isNotWall()) {
            return false;
        }
        Point tp = t.getPosition();
        return grad[tp.y][tp.x] == minG;
    }

    private boolean isGood(Tile t, int[][] grad, int curG) {
        if (!t.isNotWall()) {
            return false;
        }
        Point tp = t.getPosition();
        return grad[tp.y][tp.x] < curG;
    }

    private boolean isAcceptable(Tile t, int[][] grad, int curG) {
        if (!t.isNotWall()) {
            return false;
        }
        Point tp = t.getPosition();
        return grad[tp.y][tp.x] == curG;
    }

    private boolean isEnemy(Tile t, Player owner) {
        return t.isOccupied() && (t.getOccupant().getTeam() != owner.getTeamColor());
    }

    private boolean isAlly(Tile t, Player owner) {
        return t.isOccupied() && (t.getOccupant().getTeam() == owner.getTeamColor());
    }

    private void move(Particule p, Tile from, Tile to) {
        from.clear();
        to.setOccupant(p);
        p.setCurrentPosition(new Point(to.getPosition())); // on donne une copie
    }

    private void attack(Map<TeamColor, Player> byColor, Player attackerOwner, Particule attacker, Particule victim) {
        if (victim == null || attacker == null || attackerOwner == null) {
            return;
        }
        int steal = GameRules.ATTACK_AMOUNT;
        victim.decreaseEnergy(steal);
        attacker.increaseEnergy(steal);
        // Conversion si énergie < MIN
        if (victim.getEnergy() < GameRules.MIN_ENERGY) {
            TeamColor old = victim.getTeam();
            victim.convertTo(attacker.getTeam());
            victim.setEnergy(GameRules.MIN_ENERGY);
            Player oldOwner = byColor.get(old);
            if (oldOwner != null) {
                oldOwner.removeParticule(victim);
            }
            attackerOwner.addParticule(victim);
        }
    }

    private void transfer(Particule from, Particule to) {
        if (from == null || to == null) {
            return;
        }
        if (!GameRules.canTransfer(from, to)) {
            return;
        }
        int amount = GameRules.TRANSFER_AMOUNT;
        from.decreaseEnergy(amount);
        to.increaseEnergy(amount);
    }
}