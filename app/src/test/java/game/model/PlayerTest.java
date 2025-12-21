package game.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Player.
 */
class PlayerTest {

    private Player player;
    private Particule p1;
    private Particule p2;

    @BeforeEach
    void setUp() {
        player = new Player();
        player.setTeamColor(TeamColor.RED);
        p1 = new Particule(10, TeamColor.RED, new Point(0,0));
        p2 = new Particule(5, TeamColor.RED, new Point(1,1));
    }

    /**
     * Test de l'ajout et suppression de particules dans l'équipe.
     */
    @Test
    void testAddRemoveParticule() {
        player.addParticule(p1);
        player.addParticule(p2);
        assertEquals(2, player.getTeam().size());

        player.removeParticule(p1);
        assertEquals(1, player.getTeam().size());
        assertTrue(player.getTeam().contains(p2));
    }

    /**
     * Test de la cohérence de la couleur d'équipe.
     */
    @Test
    void testTeamConsistency() {
        player.addParticule(p1);
        player.addParticule(p2);
        assertTrue(player.checkTeamConsistency());

        p2.setTeam(TeamColor.BLUE);
        assertFalse(player.checkTeamConsistency());
    }

    /**
     * Test des getters et setters de la cible.
     */
    @Test
    void testTarget() {
        Point target = new Point(3,3);
        player.setTarget(target);
        assertEquals(target, player.getTarget());
    }

    /**
     * Test du getter et setter de la couleur d'équipe.
     */
    @Test
    void testTeamColor() {
        assertEquals(TeamColor.RED, player.getTeamColor());
        player.setTeamColor(TeamColor.BLUE);
        assertEquals(TeamColor.BLUE, player.getTeamColor());
    }

    /**
     * Test de l'ajout d'une particule dont la couleur n'était pas la même que le joueur.
     * Elle doit être convertie automatiquement.
     */
    @Test
    void testAddParticuleConversion() {
        Particule p = new Particule(8, TeamColor.BLUE, new Point(2,2));
        player.addParticule(p);
        assertEquals(TeamColor.RED, p.getTeam()); // conversion automatique
    }
}
