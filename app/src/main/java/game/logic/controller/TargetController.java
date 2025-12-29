package game.logic.controller;

import game.logic.GameState;
import game.model.Player;

public interface TargetController {
    void updateTarget(GameState gameState, Player player);
}