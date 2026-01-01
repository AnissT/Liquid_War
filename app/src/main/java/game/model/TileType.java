package game.model;

/**
 * Représente le type d'une case sur la carte.
 * EMPTY : case vide
 * WALL : mur infranchissable
 * OCCUPIED : case occupée par une particule
 */

public enum TileType {
    /** Tuile vide. */ EMPTY,
    /** Tuile mur. */ WALL,
    /** Tuile occupée par une particule. */ OCCUPIED
}
