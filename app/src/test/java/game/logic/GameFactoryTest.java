package game.logic;

import game.logic.GameConfig.*;
import game.controller.TargetController;
import game.model.*;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class GameFactoryTest {
    @Test
    void createBuildsPlayersControllersAndSpawnsParticles() {
        List<GameConfig.PlayerConfig> pcs = List.of(
                new GameConfig.PlayerConfig(TeamColor.RED, PlayerKind.HUMAN, Difficulty.EASY, ControlScheme.MOUSE),
                new GameConfig.PlayerConfig(TeamColor.BLUE, PlayerKind.AI, Difficulty.MEDIUM, ControlScheme.MOUSE)
        );
        GameConfig config = GameConfig.builder()
                .width(10)
                .height(8)
                .mapId("MAZE")              // ou null
                .particlesPerPlayer(15)
                .randomSeed(123L)
                .localMultiplayer(true)
                .soundEnabled(false)
                .setPlayers(pcs)
                .build();
        assertTrue((config.particlesPerPlayer * config.players.size()) <= (config.width * config.height));
        GameState state = GameFactory.create(config);
        assertEquals(10, state.getMap().getWidth());
        assertEquals(8, state.getMap().getHeight());
        assertEquals(2, state.getPlayers().size());
        Map<TeamColor, TargetController> ctrls = state.getControllers();
        assertTrue(ctrls.containsKey(TeamColor.RED));
        assertTrue(ctrls.containsKey(TeamColor.BLUE));
        // nb particules total = perPlayer * nbPlayers
        int total = 0;
        for (Player p : state.getPlayers()) {
            total += p.getTeam().size();
        }
        assertEquals(15 * 2, total);
        // aucune collision (1 particule par case)
        Set<Point> occupied = new HashSet<>();
        for (Player p : state.getPlayers()) {
            for (Particule part : p.getTeam()) {
                Point pos = part.getCurrentPosition();
                assertTrue(state.getMap().isInsideMap(pos), "Particule hors carte");
                assertNotNull(state.getMap().getTileAt(pos).getOccupant(), "Tuile devrait être occupée");
                assertEquals(part, state.getMap().getTileAt(pos).getOccupant(), "Occupant incohérent");
                assertTrue(occupied.add(new Point(pos)), "Deux particules sur la même case");
                assertEquals(p.getTeamColor(), part.getTeam(), "Mauvaise couleur d'équipe");
            }
        }
    }
}