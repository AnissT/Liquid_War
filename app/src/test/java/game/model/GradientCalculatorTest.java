package game.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Point;

/**
 * Tests unitaires pour la classe {@link GradientCalculator}.
 * 
 * Vérifie le calcul du gradient pour une carte avec obstacles et le comportement
 * lorsque la cible du joueur est en dehors des limites.
 */
class GradientCalculatorTest {

    private GameMap map;
    private Player player;

    /**
     * Initialise une carte de test et un joueur avant chaque test.
     */
    @BeforeEach
    void setUp() {
        // Création d'une carte 5x5 vide
        map = new GameMap(5, 5);

        // Pose quelques murs
        map.getTileAt(new Point(2, 1)).setType(TileType.WALL);
        map.getTileAt(new Point(2, 2)).setType(TileType.WALL);
        map.getTileAt(new Point(2, 3)).setType(TileType.WALL);

        // Création d'un joueur avec cible
        player = new Player();
        player.setTarget(new Point(4, 4));
        player.setTeamColor(TeamColor.RED);
    }

    /**
     * Teste le calcul du gradient pour un joueur avec une cible valide.
     * Vérifie que :
     * - La cible a un gradient 0.
     * - Les cases accessibles autour ont le gradient correct.
     * - Les murs restent à Integer.MAX_VALUE.
     * - Une case éloignée a la distance attendue.
     */
    @Test
    void testCalculateGradient() {
        int[][] gradient = GradientCalculator.calculateGradient(map, player);

        // Vérifie que la cible a bien un gradient 0
        assertEquals(0, gradient[4][4]);

        // Vérifie quelques cases autour
        assertEquals(1, gradient[3][4]); // juste au-dessus de la cible
        assertEquals(1, gradient[4][3]); // à gauche de la cible

        // Vérifie que les murs restent à Integer.MAX_VALUE
        assertEquals(Integer.MAX_VALUE, gradient[1][2]);
        assertEquals(Integer.MAX_VALUE, gradient[2][2]);

        // Vérifie qu'une case accessible loin de la cible a la bonne distance
        assertEquals(8, gradient[0][0]);
    }

    /**
     * Teste le comportement lorsque la cible du joueur est en dehors de la carte.
     * Une exception {@link IllegalArgumentException} doit être levée.
     */
    @Test
    void testTargetOutsideMap() {
        player.setTarget(new Point(10, 10)); // cible hors carte
        assertThrows(IllegalArgumentException.class, () -> {
            GradientCalculator.calculateGradient(map, player);
        });
    }
}
