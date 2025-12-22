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
        occupiedTile = new Tile(new Point(2,0), TileType.EMPTY);
        occupiedTile.setOccupant(particule);
    }

    /**
     * Teste la méthode isNotWall().
     */
    @Test
    void testIsWall() {
        assertTrue(emptyTile.isNotWall(), "Une tuile vide doit être marchable");
        assertFalse(wallTile.isNotWall(), "Un mur ne doit pas être marchable");
        assertTrue(occupiedTile.isNotWall(), "Une tuile occupée doit être marchable");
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

    @Test
    void setTypeWallClearsOccupant() {
        Tile t = new Tile(new Point(0,0), TileType.EMPTY);
        Particule p = new Particule(5, TeamColor.BLUE, new Point(0,0));
        t.setOccupant(p);
        assertTrue(t.isOccupied());
        assertNotNull(t.getOccupant());
        t.setType(TileType.WALL);
        assertNull(t.getOccupant());
        assertEquals(TileType.WALL, t.getType());
        assertFalse(t.isOccupied());
    }
}