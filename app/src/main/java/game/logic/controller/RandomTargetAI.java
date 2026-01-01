package game.logic.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;

import java.awt.Point;
import java.util.Random;

public final class RandomTargetAI implements TargetController {
    private final Random rnd;
    private final int periodTicks;
    private long nextChangeTick;

    public RandomTargetAI(long seed, int periodTicks) {
        this.rnd = new Random(seed);
        this.periodTicks = Math.max(1, periodTicks);
        this.nextChangeTick = 0;
    }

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