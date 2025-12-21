package game.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Point;

/**
 * Tests unitaires pour la classe Tile.
 */
class TileTest {

    private Tile emptyTile;
    private Tile wallTile;
    private Tile occupiedTile;
    private Particule particule;

    @BeforeEach
    void setUp() {
        emptyTile = new Tile(new Point(0, 0), TileType.EMPTY);
        wallTile = new Tile(new Point(1, 0), TileType.WALL);
        particule = new Particule(10, TeamColor.RED, new Point(2,0));
        occupiedTile = new Tile(new Point(2,0), TileType.OCCUPIED);
        occupiedTile.setOccupant(particule);
    }

    /**
     * Teste la méthode isWalkable().
     */
    @Test
    void testIsWalkable() {
        assertTrue(emptyTile.isWalkable(), "Une tuile vide doit être marchable");
        assertFalse(wallTile.isWalkable(), "Un mur ne doit pas être marchable");
        assertTrue(occupiedTile.isWalkable(), "Une tuile occupée doit être marchable");
    }

    /**
     * Teste la méthode isOccupied().
     */
    @Test
    void testIsOccupied() {
        assertFalse(emptyTile.isOccupied(), "Une tuile vide ne doit pas être occupée");
        assertFalse(wallTile.isOccupied(), "Un mur ne doit pas être occupé");
        assertTrue(occupiedTile.isOccupied(), "Une tuile avec particule doit être occupée");
    }

    /**
     * Teste la méthode isEmpty().
     */
    @Test
    void testIsEmpty() {
        assertTrue(emptyTile.isEmpty(), "Une tuile vide doit être vide");
        assertFalse(wallTile.isEmpty(), "Un mur ne doit pas être vide");
        assertFalse(occupiedTile.isEmpty(), "Une tuile occupée ne doit pas être vide");
    }

    /**
     * Teste getOccupant() et setOccupant().
     */
    @Test
    void testOccupantGetterSetter() {
        assertNull(emptyTile.getOccupant(), "Une tuile vide ne doit pas avoir d'occupant");
        emptyTile.setOccupant(particule);
        assertEquals(particule, emptyTile.getOccupant(), "L'occupant doit être défini correctement");
        emptyTile.setOccupant(null);
        assertNull(emptyTile.getOccupant(), "L'occupant doit pouvoir être retiré");
    }

    /**
     * Teste la méthode clear().
     */
    @Test
    void testClear() {
        occupiedTile.clear();
        assertNull(occupiedTile.getOccupant(), "Après clear, il ne doit y avoir aucun occupant");
        assertTrue(occupiedTile.isEmpty(), "Après clear, la tuile doit être vide");
    }
}