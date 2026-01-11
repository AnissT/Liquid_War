package game.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Particule;
import game.model.Player;
import game.model.TeamColor;

import java.awt.Point;
import java.util.List;
import java.util.Random;

/**
 * IA "Hunter" (niveau difficile basique) : vise les ennemis.
 *
 * <p>
 * Cette IA choisit périodiquement une cible correspondant au "centre de masse"
 * des particules ennemies (moyenne des positions). L'idée est d'avoir un comportement
 * crédible et agressif : elle tend à regrouper ses particules vers les zones où se
 * trouvent la majorité des ennemis.
 * </p>
 *
 * <p>
 * Pour éviter un mouvement trop parfait et robotique, un bruit aléatoire (jitter)
 * peut être appliqué à la cible, puis la position est contrainte aux limites de la carte.
 * </p>
 *
 * <p>
 * Si aucun ennemi n'existe (ex: partie déjà gagnée ou ennemis éliminés), l'IA choisit
 * une cible aléatoire sur la carte.
 * </p>
 */
public class HunterTargetAI implements TargetController {
    /** Source d'aléa utilisée pour la cible de repli et le jitter. */
    private final Random rnd;

    /**
     * Période de mise à jour de la cible (en ticks).
     * <p>Plus la valeur est grande, plus la cible change lentement.</p>
     */
    private final int periodTicks;

    /**
     * Amplitude maximale du bruit ajouté à la cible (en tuiles).
     * <p>0 = aucun bruit.</p>
     */
    private final int jitter;

     /**
     * Construit une IA Hunter.
     *
     * @param seed        graine de génération pseudo-aléatoire
     * @param periodTicks nombre de ticks entre deux recalculs de cible (minimum 1)
     * @param jitter      amplitude du bruit appliqué à la cible (minimum 0)
     */
    public HunterTargetAI(long seed, int periodTicks, int jitter) {
        this.rnd = new Random(seed);
        this.periodTicks = Math.max(1, periodTicks);
        this.jitter = Math.max(0, jitter);
    }

     /**
     * Contraint un point aux limites de la carte.
     *
     * @param p   point à contraindre
     * @param map carte
     * @return un point dans {@code [0..width-1] x [0..height-1]}
     */
    private static Point clampToMap(Point p, GameMap map) {
        int x = Math.max(0, Math.min(map.getWidth() - 1, p.x));
        int y = Math.max(0, Math.min(map.getHeight() - 1, p.y));
        return new Point(x, y);
    }

     /**
     * Met à jour la cible du joueur contrôlé.
     *
     * <p>
     * Tous les {@code periodTicks}, calcule la moyenne des positions des particules ennemies
     * et vise ce point (avec éventuellement un léger jitter), afin de "chasser" les adversaires.
     * </p>
     *
     * @param state  état courant du jeu (carte, joueurs, tick)
     * @param player joueur dont la cible est mise à jour
     */
    @Override
    public void updateTarget(GameState state, Player player) {
        long tick = state.getTick();
        if ((tick % periodTicks) != 0) {
            return;
        }
        TeamColor me = player.getTeamColor();
        List<Player> players = state.getPlayers();
        long sx = 0, sy = 0, n = 0;
        for (Player other : players) {
            if ((other.getTeamColor() == null) || (other.getTeamColor() == me)) {
                continue;
            }
            for (Particule e : other.getTeam()) {
                Point p = e.getCurrentPosition();
                sx += p.x;
                sy += p.y;
                n++;
            }
        }
        GameMap map = state.getMap();
        Point target;
        if (n == 0) {
            // Aucun ennemi => cible random "safe"
            target = new Point(rnd.nextInt(map.getWidth()), rnd.nextInt(map.getHeight()));
        } else {
            int x = (int) Math.round((double) sx / n);
            int y = (int) Math.round((double) sy / n);
            if (jitter > 0) {
                x += rnd.nextInt(2 * jitter + 1) - jitter;
                y += rnd.nextInt(2 * jitter + 1) - jitter;
            }
            target = clampToMap(new Point(x, y), map);
        }
        player.setTarget(target);
    }
}
