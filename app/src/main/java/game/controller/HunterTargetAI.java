package game.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Particule;
import game.model.Player;
import game.model.TeamColor;

import java.awt.Point;
import java.util.List;
import java.util.Random;

public class HunterTargetAI implements TargetController {
    private final Random rnd;
    private final int periodTicks;
    private final int jitter;

    public HunterTargetAI(long seed, int periodTicks, int jitter) {
        this.rnd = new Random(seed);
        this.periodTicks = Math.max(1, periodTicks);
        this.jitter = Math.max(0, jitter);
    }

    private static Point clampToMap(Point p, GameMap map) {
        int x = Math.max(0, Math.min(map.getWidth() - 1, p.x));
        int y = Math.max(0, Math.min(map.getHeight() - 1, p.y));
        return new Point(x, y);
    }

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
