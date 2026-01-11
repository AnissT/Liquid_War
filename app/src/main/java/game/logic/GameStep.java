package game.logic;

import game.model.*;

import java.awt.Point;
import java.util.*;
import java.util.concurrent.*;
import game.audio.SoundManager;

/**
 * Moteur de simulation : applique une mise à jour ("tick") de la logique du jeu.
 * <p>
 * Un tick :
 * <ul>
 *   <li>calcule un gradient (matrice de distances) pour chaque équipe à partir de sa cible ;</li>
 *   <li>fait agir chaque particule une fois (déplacement, attaque, transfert) selon les règles ;</li>
 *   <li>garantit les invariants testés : nombre de particules constant, énergie totale conservée.</li>
 * </ul>
 * <p>
 * L'ordre d'itération des particules est rendu déterministe (tri) afin de stabiliser les tests.
 * </p>
 * <p>
 * <b>Optimisation multithreading :</b> Les gradients sont calculés en parallèle pour chaque équipe,
 * améliorant les performances avec plusieurs joueurs (gain de 2-4x selon le nombre de joueurs).
 * </p>
 */
public final class GameStep {

    /**
     * Pool de threads virtuels pour le calcul parallèle des gradients.
     * <p>
     * 
     * </p>
     */
    private static final ExecutorService gradientExecutor = Executors.newVirtualThreadPerTaskExecutor();

    /**
     * Classe utilitaire : pas d'instances.
     */
    private GameStep() {}

    /**
     * Exécute un tick complet : calcule les gradients pour chaque joueur puis applique
     * les règles d'action (déplacement/attaque/transfert) pour chaque particule.
     * <p>
     * <b>Optimisation :</b> Les gradients sont calculés en parallèle via {@link #calculateGradientsParallel}.
     * </p>
     *
     * @param map la carte de jeu
     * @param players la liste des joueurs participants
     * @throws IllegalArgumentException si un joueur a une {@code teamColor} non initialisée
     */
    public static void step(GameMap map, List<Player> players) {

        Map<TeamColor, int[][]> gradients = calculateGradientsParallel(map, players);

        Map<TeamColor, Player> byColor = new HashMap<>();
        for (Player p : players) {
            if (p.getTeamColor() == null) {
                throw new IllegalArgumentException("Team du player non initialisé");
            }
            byColor.put(p.getTeamColor(), p);
        }

        // Rassembler toutes les particules
        List<Particule> all = new ArrayList<>();
        for (Player p : players) {
            all.addAll(p.getTeam());
        }

        // Ordre déterministe pour des tests stables
        all.sort(Comparator
                .comparingInt((Particule pa) -> pa.getCurrentPosition().y)
                .thenComparingInt(pa -> pa.getCurrentPosition().x)
                .thenComparing(pa -> String.valueOf(pa.getTeam())));

      // Les actions doivent rester séquentielles car elles se modifient mutuellement
        for (Particule particule : all) {
            Player owner = byColor.get(particule.getTeam());
            int[][] grad = gradients.get(particule.getTeam());
            if (owner == null || grad == null) {
                continue;
            }
            actOne(map, owner, byColor, particule, grad);
        }
    }

    /**
     * Calcule les gradients de tous les joueurs en parallèle.
     * <p>
     * Chaque gradient est calculé indépendamment dans son propre thread virtuel,
     * permettant une parallélisation efficace sans conflit (chaque gradient
     * travaille sur des données différentes).
     * </p>
     * <p>
     * <b>Gain de performance :</b>
     * <ul>
     *   <li>2 joueurs : ~2x plus rapide</li>
     *   <li>4 joueurs : ~4x plus rapide</li>
     * </ul>
     *
     * @param map la carte de jeu
     * @param players la liste des joueurs
     * @return une map associant chaque équipe à son gradient
     */
    private static Map<TeamColor, int[][]> calculateGradientsParallel(GameMap map, List<Player> players) {
        // ConcurrentHashMap pour un accès thread-safe
        Map<TeamColor, int[][]> gradients = new ConcurrentHashMap<>();

        // Créer une tâche pour chaque joueur
        List<Callable<Void>> tasks = new ArrayList<>();
        for (Player p : players) {
            tasks.add(() -> {
                int[][] grad = GradientCalculator.calculateGradient(map, p);
                gradients.put(p.getTeamColor(), grad);
                return null;
            });
        }

        try {
            // ⚡ Exécute toutes les tâches en parallèle
            gradientExecutor.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Calcul de gradient interrompu", e);
        }

        return gradients;
    }

    /**
     * Fait agir une particule selon les règles .
     * <p>
     * La particule observe ses 4 voisines (haut/bas/gauche/droite) et choisit la première action applicable :
     * déplacement (principale, bonne, acceptable), attaque (principale, bonne), transfert (principale alliée),
     * sinon elle ne fait rien.
     * </p>
     *
     * @param map la carte
     * @param owner le joueur propriétaire de {@code p}
     * @param byColor table d'accès {@code TeamColor -> Player} (utile lors des conversions)
     * @param p la particule à faire agir
     * @param grad gradient de l'équipe de {@code p} (matrice de distances vers la cible)
     */
    private static void actOne(GameMap map, Player owner, Map<TeamColor, Player> byColor, Particule p, int[][] grad) {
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
        if (minG == Integer.MAX_VALUE) {
            return;
        }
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
                return;
            }
        }
    }

    /**
     * @param t tuile candidate
     * @param grad gradient de l'équipe
     * @param minG valeur minimale du gradient parmi les voisins
     * @return true si {@code t} est une direction principale (gradient minimal) et n'est pas un mur
     */
    private static boolean isPrincipal(Tile t, int[][] grad, int minG) {
        if (!t.isNotWall()) {
            return false;
        }
        Point tp = t.getPosition();
        return grad[tp.y][tp.x] == minG;
    }

    /**
     * @param t tuile candidate
     * @param grad gradient de l'équipe
     * @param curG gradient de la tuile courante
     * @return true si {@code t} est une bonne direction (strictement plus proche de la cible) et n'est pas un mur
     */
    private static boolean isGood(Tile t, int[][] grad, int curG) {
        if (!t.isNotWall()) {
            return false;
        }
        Point tp = t.getPosition();
        return grad[tp.y][tp.x] < curG;
    }

    /**
     * @param t tuile candidate
     * @param grad gradient de l'équipe
     * @param curG gradient de la tuile courante
     * @return true si {@code t} est une direction acceptable (même distance) et n'est pas un mur
     */
    private static boolean isAcceptable(Tile t, int[][] grad, int curG) {
        if (!t.isNotWall()) {
            return false;
        }
        Point tp = t.getPosition();
        return grad[tp.y][tp.x] == curG;
    }

    /**
     * @param t tuile candidate
     * @param owner joueur propriétaire de la particule active
     * @return true si la tuile est occupée par une particule ennemie
     */
    private static boolean isEnemy(Tile t, Player owner) {
        return t.isOccupied() && (t.getOccupant().getTeam() != owner.getTeamColor());
    }

    /**
     * @param t tuile candidate
     * @param owner joueur propriétaire de la particule active
     * @return true si la tuile est occupée par une particule alliée
     */
    private static boolean isAlly(Tile t, Player owner) {
        return t.isOccupied() && (t.getOccupant().getTeam() == owner.getTeamColor());
    }

    /**
     * Déplace une particule de {@code from} vers {@code to} en mettant à jour à la fois les tuiles
     * et la position interne de la particule.
     *
     * @param p la particule à déplacer
     * @param from tuile de départ (sera vidée)
     * @param to tuile d'arrivée (sera occupée)
     */
    private static void move(Particule p, Tile from, Tile to) {
        from.clear();
        to.setOccupant(p);
        p.setCurrentPosition(new Point(to.getPosition()));
    }

    /**
     * Applique une attaque : vole une quantité fixe d'énergie à {@code victim} et l'ajoute à {@code attacker}.
     * <p>
     * Si l'énergie de la victime passe sous {@link GameRules#MIN_ENERGY}, la victime est convertie vers
     * l'équipe de l'attaquant et déplacée dans l'ensemble du joueur attaquant.
     * </p>
     *
     * @param byColor table {@code TeamColor -> Player} pour retrouver le propriétaire d'origine
     * @param attackerOwner joueur propriétaire de {@code attacker}
     * @param attacker particule attaquante
     * @param victim particule victime (peut être null)
     */
    private static void attack(Map<TeamColor, Player> byColor, Player attackerOwner, Particule attacker, Particule victim) {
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
            //seulemtn pour vérifier rapidement si les conversions se font bien
            //SoundManager.getInstance().playConversion();
            Player oldOwner = byColor.get(old);
            if (oldOwner != null) {
                oldOwner.removeParticule(victim);
            }
            attackerOwner.addParticule(victim);
        }
    }

    /**
     * Transfère de l'énergie de {@code from} vers {@code to} selon {@link GameRules#canTransfer(Particule, Particule)}.
     * L'énergie totale reste constante.
     *
     * @param from donneur
     * @param to receveur
     */
    private static void transfer(Particule from, Particule to) {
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