package game.logic;

import game.model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.Point;
import java.util.List;

public class GameStepTest {
    @Test
    void particleMovesToPrincipalFreeTile() {
        GameMap map = new GameMap(3, 1);
        Player red = new Player();
        red.setTeamColor(TeamColor.RED);
        red.setTarget(new Point(2, 0));
        Particule pr = new Particule(5, TeamColor.RED, new Point(0, 0));
        red.addParticule(pr);
        map.getTileAt(new Point(0, 0)).setOccupant(pr);
        new GameStep().step(map, List.of(red));
        assertEquals(new Point(1, 0), pr.getCurrentPosition(), "La particule doit avancer vers la cible");
        assertTrue(map.getTileAt(new Point(1, 0)).isOccupied(), "La case d'arrivée doit être occupée");
        assertTrue(map.getTileAt(new Point(0, 0)).isEmpty(), "La case de départ doit être vide");
    }

    @Test
    void particleAttacksEnemyOnPrincipalTile() {
        GameMap map = new GameMap(3, 1);
        Player red = new Player();
        red.setTeamColor(TeamColor.RED);
        red.setTarget(new Point(2, 0));
        Player blue = new Player();
        blue.setTeamColor(TeamColor.BLUE);
        blue.setTarget(new Point(0, 0));
        Particule attacker = new Particule(5, TeamColor.RED, new Point(0, 0));
        Particule victim = new Particule(5, TeamColor.BLUE, new Point(1, 0));
        red.addParticule(attacker);
        blue.addParticule(victim);
        map.getTileAt(new Point(0, 0)).setOccupant(attacker);
        map.getTileAt(new Point(1, 0)).setOccupant(victim);
        int totalBefore = attacker.getEnergy() + victim.getEnergy();
        new GameStep().step(map, List.of(red, blue));
        // pas de déplacement => juste attaque
        assertEquals(new Point(0, 0), attacker.getCurrentPosition());
        assertEquals(totalBefore, attacker.getEnergy() + victim.getEnergy());
        // test l'attaque
        assertTrue(attacker.getEnergy() > 5);
        assertTrue(victim.getEnergy() < 5);
    }

    @Test
    void victimConvertsWhenEnergyDropsBelowMin() {
        GameMap map = new GameMap(3, 1);
        Player red = new Player();
        red.setTeamColor(TeamColor.RED);
        red.setTarget(new Point(2, 0));
        Player blue = new Player();
        blue.setTeamColor(TeamColor.BLUE);
        blue.setTarget(new Point(0, 0));
        Particule attacker = new Particule(5, TeamColor.RED, new Point(0, 0));
        Particule victim = new Particule(1, TeamColor.BLUE, new Point(1, 0));
        red.addParticule(attacker);
        blue.addParticule(victim);
        map.getTileAt(new Point(0, 0)).setOccupant(attacker);
        map.getTileAt(new Point(1, 0)).setOccupant(victim);
        int countBefore = red.getTeam().size() + blue.getTeam().size();
        new GameStep().step(map, List.of(red, blue));
        assertEquals(countBefore, red.getTeam().size() + blue.getTeam().size(), "Le nombre total de particules doit rester constant");
        assertEquals(TeamColor.RED, victim.getTeam(), "La particule doit être convertie");
        assertTrue(red.getTeam().contains(victim), "Elle doit être dans l'équipe rouge");
        assertFalse(blue.getTeam().contains(victim), "Elle doit être retirée de l'équipe bleue");
        assertEquals(GameRules.MIN_ENERGY, victim.getEnergy(), "Son énergie doit être reset au minimum");
    }

    @Test
    void transferHappensWhenPrincipalIsAllyAndNoMovePossible() {
        GameMap map = new GameMap(2, 1);
        Player red = new Player();
        red.setTeamColor(TeamColor.RED);
        red.setTarget(new Point(1, 0));
        Particule giver = new Particule(5, TeamColor.RED, new Point(0, 0));
        Particule receiver = new Particule(2, TeamColor.RED, new Point(1, 0));
        red.addParticule(giver);
        red.addParticule(receiver);
        map.getTileAt(new Point(0, 0)).setOccupant(giver);
        map.getTileAt(new Point(1, 0)).setOccupant(receiver);
        int totalBefore = giver.getEnergy() + receiver.getEnergy();
        new GameStep().step(map, List.of(red));
        assertEquals(totalBefore, giver.getEnergy() + receiver.getEnergy(), "Énergie totale conservée");
        assertEquals(4, giver.getEnergy(), "Le donneur doit perdre 1");
        assertEquals(3, receiver.getEnergy(), "Le receveur doit gagner 1");
        assertEquals(new Point(0, 0), giver.getCurrentPosition(), "Pas de déplacement dans ce cas");
    }
}
