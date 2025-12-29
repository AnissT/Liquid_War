package game.logic;

import game.logic.controller.TargetController;
import game.model.GameMap;
import game.model.Player;
import game.model.TeamColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;


public final class GameState {
    private final GameMap map;
    private final List<Player> players;
    private final Map<TeamColor, TargetController> controllers;
    private long tick;

    public GameState(GameMap map, List<Player> players, Map<TeamColor, TargetController> controllers, long tick) {
        this.map = map;
        this.players = List.copyOf(players);
        this.controllers = Map.copyOf(controllers);
        this.tick = 0;
    }

    public GameMap getMap() {
        return map;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Map<TeamColor, TargetController> getControllers() {
        return controllers;
    }

    public long getTick() {
        return tick;
    }

    public void incrementTick() {
        tick++;
    }
}
