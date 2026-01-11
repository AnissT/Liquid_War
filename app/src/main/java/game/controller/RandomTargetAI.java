package game.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;

import java.awt.Point;
import java.util.Random;

/**
 * IA "moyenne" qui déplace périodiquement sa cible vers une case aléatoire de la carte.
 *
 * <p>
 * Le comportement est le suivant :
 * <ul>
 *   <li>tant que le tick courant ({@link GameState#getTick()}) est strictement inférieur à {@code nextChangeTick},
 *       la cible n'est pas modifiée ;</li>
 *   <li>dès que le tick courant atteint {@code nextChangeTick}, une nouvelle cible aléatoire
 *       (x,y) est tirée uniformément dans les bornes de la carte, puis appliquée au joueur.</li>
 * </ul>
 * </p>
 *
 * <p>
 * La période de changement est paramétrable via {@code periodTicks} (minimum 1).
 * Un {@code seed} permet de rendre le comportement déterministe (utile pour les tests).
 * </p>
 */
public final class RandomTargetAI implements TargetController {
    /** Générateur pseudo-aléatoire utilisé pour tirer des cibles sur la carte. */
    private final Random rnd;

    /** Nombre de ticks entre deux changements de cible (minimum 1). */
    private final int periodTicks;

    /** Prochain tick auquel la cible doit être changée. */
    private long nextChangeTick;

    /**
     * Construit une IA aléatoire.
     *
     * @param seed        graine du générateur aléatoire (pour reproductibilité)
     * @param periodTicks nombre de ticks entre deux changements de cible (minimum 1)
     */
    public RandomTargetAI(long seed, int periodTicks) {
        this.rnd = new Random(seed);
        this.periodTicks = Math.max(1, periodTicks);
        this.nextChangeTick = 0;
    }

    /**
     * Met à jour la cible du joueur si la période est écoulée.
     *
     * @param state  état courant du jeu (permet d'accéder au tick et aux dimensions de la carte)
     * @param player joueur contrôlé par cette IA
     */
    @Override
    public void updateTarget(GameState state, Player player) {
        if (state.getTick() >= nextChangeTick) {
            GameMap map = state.getMap();
            int x = rnd.nextInt(map.getWidth());
            int y = rnd.nextInt(map.getHeight());
            player.setTarget(new Point(x, y));
            nextChangeTick = state.getTick() + periodTicks;
        }
    }
}