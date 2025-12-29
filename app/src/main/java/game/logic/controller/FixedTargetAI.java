package game.logic.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;

import java.awt.Point;

public final class FixedTargetAI implements TargetController {
    @Override
    public void updateTarget(GameState state, Player player) {
        GameMap map = state.getMap();
        player.setTarget(new Point(map.getWidth()/2, map.getHeight()/2));
    }
}
