package game.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Point;
import java.util.List;



/**
 * Tests unitaires pour la classe GameMap.
 */
class GameMapTest {

    private GameMap map;

    @BeforeEach
    void setUp() {
        map = new GameMap(3, 3);
    }

    /**
     * Teste getTileAt() et setTileAt().
     */
    @Test
    void testGetSetTileAt() {
        Tile t = map.getTileAt(new Point(0, 0));
        assertEquals(TileType.EMPTY, t.getType(), "Tuile initialisée vide");
        
        map.setTileAt(new Point(0,0), TileType.WALL);
        assertEquals(TileType.WALL, map.getTileAt(new Point(0,0)).getType(), "Le type de tuile doit être mis à jour");
    }

    /**
     * Teste isInsideMap().
     */
    @Test
    void testIsInsideMap() {
        assertTrue(map.isInsideMap(new Point(0,0)), "Coordonnée (0,0) doit être dans la carte");
        assertTrue(map.isInsideMap(new Point(2,2)), "Coordonnée (2,2) doit être dans la carte");
        assertFalse(map.isInsideMap(new Point(3,3)), "Coordonnée (3,3) doit être hors carte");
        assertFalse(map.isInsideMap(new Point(-1,0)), "Coordonnée négative doit être hors carte");
    }

    /**
     * Teste isFree().
     */
    @Test
    void testIsFree() {
        assertTrue(map.isFree(new Point(1,1)), "Une tuile vide doit être libre");
        map.getTileAt(new Point(1,1)).setOccupant(new Particule(5, TeamColor.RED, new Point(1,1)));
        assertFalse(map.isFree(new Point(1,1)), "Une tuile occupée ne doit pas être libre");
        map.setTileAt(new Point(1,1), TileType.WALL);
        assertFalse(map.isFree(new Point(1,1)), "Une tuile mur ne doit pas être libre");
        assertNull(map.getTileAt(new Point(1,1)).getOccupant(), "Un mur ne doit pas avoir d'occupant");
    }

    /**
     * Teste getNeighbors().
     */
    @Test
    void testGetNeighbors() {
        List<Tile> neighbors = map.getNeighbors(new Point(1,1));
        assertEquals(4, neighbors.size(), "Une tuile interne doit avoir 4 voisins");
        
        List<Tile> cornerNeighbors = map.getNeighbors(new Point(0,0));
        assertEquals(2, cornerNeighbors.size(), "Une tuile en coin doit avoir 2 voisins");
    }
}