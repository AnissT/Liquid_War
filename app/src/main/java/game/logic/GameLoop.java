package game.logic;

import game.logic.controller.TargetController;
import game.model.Player;
import game.model.TeamColor;

import java.util.Map;


public final class GameLoop {
    private GameLoop() {
    }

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
