package game.logic.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;

import java.awt.Point;

public final class HumanPointerController implements TargetController {
    private volatile Point desiredTarget = new Point(0,0);
    
    public void setDesiredTarget(Point p) {
        if(p != null) {
            this.desiredTarget = new Point(p);
        }
    }

    private static Point clampToMap(Point p, GameMap map) {
        int x = Math.max(0, Math.min(map.getWidth() - 1, p.x));
        int y = Math.max(0, Math.min(map.getHeight() - 1, p.y));
        return new Point(x, y);
    }

    @Override
    public void updateTarget(GameState state, Player player) {
        GameMap map = state.getMap();
        Point t = clampToMap(desiredTarget, map);
        player.setTarget(t);
    }
}
