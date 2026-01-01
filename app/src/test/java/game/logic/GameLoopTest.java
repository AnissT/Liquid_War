package game.logic;

import game.logic.controller.FixedTargetAI;
import game.model.*;

import java.awt.Point;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameLoopTest {
    @Test
    void tickUpdatesTargetAndIncrementsCounter() {
        GameMap map = new GameMap(5, 5);
        Player red = new Player();
        red.setTeamColor(TeamColor.RED);
        red.setTarget(new Point(0, 0));
        Particule pr = new Particule(GameRules.MIN_ENERGY, TeamColor.RED, new Point(0, 0));
        red.addParticule(pr);
        map.getTileAt(new Point(0, 0)).setOccupant(pr);
        GameState state = new GameState(map, List.of(red), Map.of(TeamColor.RED, new FixedTargetAI()), 0L);
        assertEquals(0L, state.getTick());
        GameLoop.tick(state);
        assertEquals(1L, state.getTick());
        assertEquals(new Point(2, 2), red.getTarget(), "FixedTargetAI doit mettre la cible au centre");
    }
}