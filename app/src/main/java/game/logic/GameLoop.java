package game.logic;

import game.logic.controller.TargetController;
import game.model.Player;
import game.model.TeamColor;

import java.util.Map;


/**
 * Boucle de simulation (logique) du jeu, indépendante du rendu.
 * <p>
 * Un appel à {@link #tick(GameState)} correspond à un "tick" (une mise à jour) de la simulation :
 * </p>
 * <ol>
 *   <li>Mise à jour des cibles (humains/IA) via les {@link TargetController}.</li>
 *   <li>Application d'un pas de simulation : gradients + déplacements + interactions via {@link GameStep}.</li>
 *   <li>Incrément du compteur de tick dans l'état.</li>
 * </ol>
 *
 * <p>
 * L'interface graphique peut appeler {@code tick} à fréquence fixe (ex: 60 FPS) ou variable.
 * </p>
 */
public final class GameLoop {
    /** Constructeur privé : classe utilitaire. */
    private GameLoop() {
    }

    /**
     * Exécute un tick de simulation sur l'état fourni.
     * <p>
     * Cette méthode modifie {@code state} : cibles, positions/énergies des particules, compteur de tick.
     * </p>
     *
     * @param state état courant du jeu
     * @throws NullPointerException si {@code state} est {@code null}
     */
    public static void tick(GameState state) {
        Map<TeamColor, TargetController> ctrls = state.getControllers();
        for (Player p : state.getPlayers()) {
            TeamColor c = p.getTeamColor();
            TargetController ctrl = ctrls.get(c);
            if (ctrl != null) {
                ctrl.updateTarget(state, p);
            }
        }
        GameStep.step(state.getMap(), state.getPlayers());
        state.incrementTick();
    }
}
