package game.logic;

import game.logic.GameConfig.ControlScheme;
import game.logic.GameConfig.PlayerKind;
import game.logic.controller.*;
import game.model.*;

import java.awt.Point;
import java.util.*;

public final class GameFactory {
    private GameFactory() {
    }

    private static Point defaultStartTarget(GameMap map, int idx) {
        int w = map.getWidth();
        int h = map.getHeight();
        return switch (idx % 4) {
            case 0 -> new Point(0, 0);
            case 1 -> new Point(w - 1, 0);
            case 2 -> new Point(0, h - 1);
            default -> new Point(w - 1, h - 1);
        };
    }

    private static TargetController buildController(GameConfig.PlayerConfig pc, long seed) {
        if (pc.kind() == PlayerKind.HUMAN) {
            return (pc.controlscheme() == ControlScheme.KEYS) ? new KeyboardTargetController() : new HumanPointerController();
        }
        return switch (pc.difficulty()) {
            case EASY -> new FixedTargetAI();
            case MEDIUM -> new RandomTargetAI(seed, 30);
            case HARD -> new RandomTargetAI(seed, 15); // placeholder
        };
    }

    public static GameState create(GameConfig config) {
        GameMap map = new GameMap(config.width(), config.height());
        List<Player> players = new ArrayList<>();
        Map<TeamColor, TargetController> controllers = new HashMap<>();
        int i = 0;
        for (GameConfig.PlayerConfig pc : config.players()) {
            Player p = new Player();
            p.setTeamColor(pc.color());
            p.setTarget(defaultStartTarget(map, i));
            players.add(p);
            controllers.put(pc.color(), buildController(pc, config.randomSeed() + 2));
            i++;
        }
        spawnBasic(map, players, config.particlesPerPlayer(), config.randomSeed());
        return new GameState(map, players, controllers, 0L);
    }

    private static void spawnBasic(GameMap map, List<Player> players, int perPlayer, long seed) {
        Random rnd = new Random(seed);
        int w = map.getWidth();
        int h = map.getHeight();
        int maxPossible = w * h;
        int needed = perPlayer * players.size();
        if (needed > maxPossible) {
            throw new IllegalArgumentException("Trop de particules pour la taille de carte : " + needed + " > " + maxPossible);
        }
        for (Player p : players) {
            int spawned = 0;
            int guard = 0;
            while (spawned < perPlayer && guard < w * h * 50) {
                int x = rnd.nextInt(w);
                int y = rnd.nextInt(h);
                Point pos = new Point(x, y);
                if (!map.isFree(pos)) {
                    guard++;
                    continue;
                }
                Particule part = new Particule(GameRules.MIN_ENERGY, p.getTeamColor(), new Point(pos));
                p.addParticule(part);
                map.getTileAt(pos).setOccupant(part);
                spawned++;
                guard++;
            }
            if (spawned != perPlayer) {
                throw new IllegalStateException("Spawn incomplet pour " + p.getTeamColor() + " : " + spawned + "/" + perPlayer);
            }
        }
    }
}
