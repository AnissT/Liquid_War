package game.model;

import java.awt.Point;

/**
 * Représente une tuile sur la carte du jeu Liquid War.
 * <p>
 * Chaque tuile a une position (x, y) et un type (vide, mur, occupée). 
 * Cette classe fournit des méthodes pour obtenir et modifier la position et le type,
 * ainsi que pour vérifier si la tuile est accessible, occupée ou vide.
 * </p>
 */
public class Tile {
    
    private Point position; 
    private TileType type; 

    /**
     * Initialise une tuile avec une position et un type spécifiés.
     *
     * @param position la position de la tuile sur la carte
     * @param type     le type de la tuile (EMPTY, WALL, OCCUPIED)
     */
    public Tile(Point position, TileType type) {
        this.position = position;
        this.type = type;
    }

    /**
     * Retourne la position de la tuile.
     *
     * @return la position de type Point
     */
    public Point getPosition() {
        return position;
    }

    /**
     * Retourne le type de la tuile.
     *
     * @return le type de la tuile
     */
    public TileType getType() {
        return type;
    }

    /**
     * Modifie la position de la tuile.
     *
     * @param position la nouvelle position
     */
    public void setPosition(Point position) {
        this.position = position;
    }

    /**
     * Modifie le type de la tuile.
     *
     * @param type le nouveau type de la tuile
     */
    public void setType(TileType type) {
        this.type = type;
    }   

    /**
     * Vérifie si la tuile peut être traversée (n'est pas un mur).
     *
     * @return true si la tuile est marchable, false sinon
     */
    public boolean isWalkable() {
        return this.type != TileType.WALL;
    }

    /**
     * Vérifie si la tuile est occupée par une particule.
     *
     * @return true si la tuile est occupée, false sinon
     */
    public boolean isOccupied() {
        return this.type == TileType.OCCUPIED;
    }

    /**
     * Vérifie si la tuile est vide.
     *
     * @return true si la tuile est vide, false sinon
     */
    public boolean isEmpty() {
        return this.type == TileType.EMPTY;
    }
}

