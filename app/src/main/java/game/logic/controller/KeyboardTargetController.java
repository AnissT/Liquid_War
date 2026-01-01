package game.logic.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;

import java.awt.Point;

public final class KeyboardTargetController implements TargetController {
    private final Point target = new Point(0,0);

    public void setTarget(Point p) {
        if (p != null) {
            target.x = p.x;
            target.y = p.y;
        }
    }

    public void move(int dx, int dy) {
        target.translate(dx, dy);
    }

    @Override
    public void updateTarget(GameState state, Player player) {
        GameMap map = state.getMap();
        if (target.x < 0) {
            target.x = 0;
        }
        if (target.y < 0) {
            target.y = 0;
        }
        if (target.x >= map.getWidth()) {
            target.x = map.getWidth() - 1;
        }
        if (target.y >= map.getHeight()) {
            target.y = map.getHeight() - 1;
        }
        player.setTarget(new Point(target));
    }
}
