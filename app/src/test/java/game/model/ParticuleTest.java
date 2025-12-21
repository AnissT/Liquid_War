package game.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Particule.
 */
class ParticuleTest {

    private Particule particule;

    @BeforeEach
    void setUp() {
        particule = new Particule(10, TeamColor.RED, new Point(0, 0));
    }

    /**
     * Test du getter et setter d'énergie.
     */
    @Test
    void testEnergy() {
        assertEquals(10, particule.getEnergy());
        particule.setEnergy(20);
        assertEquals(20, particule.getEnergy());
    }

    /**
     * Test des méthodes increaseEnergy et decreaseEnergy.
     */
    @Test
    void testEnergyIncreaseDecrease() {
        particule.increaseEnergy(5);
        assertEquals(15, particule.getEnergy());
        particule.decreaseEnergy(3);
        assertEquals(12, particule.getEnergy());
    }

    /**
     * Test de la méthode isAlive.
     */
    @Test
    void testIsAlive() {
        assertTrue(particule.isAlive());
        particule.setEnergy(0);
        assertFalse(particule.isAlive());
    }

    /**
     * Test du getter et setter de l'équipe.
     */
    @Test
    void testTeam() {
        assertEquals(TeamColor.RED, particule.getTeam());
        particule.setTeam(TeamColor.BLUE);
        assertEquals(TeamColor.BLUE, particule.getTeam());
    }

    /**
     * Test du getter et setter de la position.
     */
    @Test
    void testCurrentPosition() {
        assertEquals(new Point(0, 0), particule.getCurrentPosition());
        Point newPos = new Point(5, 5);
        particule.setCurrentPosition(newPos);
        assertEquals(newPos, particule.getCurrentPosition());
    }

    /**
     * Test de la méthode convertTo.
     */
    @Test
    void testConvertTo() {
        particule.convertTo(TeamColor.YELLOW);
        assertEquals(TeamColor.YELLOW, particule.getTeam());
    }
}
