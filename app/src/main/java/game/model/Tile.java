package game.model;

import java.awt.Point;

/**
 * Représente une tuile sur la carte du jeu Liquid War.
 * <p>
 * Chaque tuile a une position (x, y) et un type (vide, mur, occupée), ainsi qu'une particule
 * occupant éventuellement présente sur la tuile.   
 * Cette classe fournit des méthodes pour obtenir et modifier la position et le type,
 * ainsi que pour vérifier si la tuile est accessible, occupée ou vide.
 * </p>
 */
public class Tile {
    
    private Point position; 
    private TileType type; 
    private Particule occupant;

    /**
     * Initialise une tuile avec une position et un type spécifiés.
     *
     * @param position la position de la tuile sur la carte
     * @param type     le type de la tuile (EMPTY, WALL, OCCUPIED)      
     */
    public Tile(Point position, TileType type) {
        this.position = position;
        this.type = type;
        this.occupant = null;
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
     * <p>
     * Invariant : une tuile de type {@link TileType#WALL} ou {@link TileType#EMPTY} ne doit pas contenir
     * d'occupant. Si on assigne l'un de ces types, l'occupant est donc supprimé.
     * </p>
     *
     * @param type le nouveau type de la tuile
     */
    public void setType(TileType type) {
        this.type = type;
        if(type == TileType.WALL || type == TileType.EMPTY) {
            this.occupant = null;
        }
    }   

    /**
     * Vérifie si la tuile peut être traversée (n'est pas un mur).
     *
     * @return {@code true} si la tuile n'est pas un mur , {@code false} sinon
     */
    public boolean isNotWall() {
        return this.type != TileType.WALL;
    }

    /**
     * Vérifie si la tuile est occupée par une particule.
     *
     * @return true si la tuile est occupée, false sinon
     */
    public boolean isOccupied() {
        return this.type == TileType.OCCUPIED && this.occupant != null;
    }

    /**
     * Vérifie si la tuile est vide.
     *
     * @return true si la tuile est vide, false sinon
     */
    public boolean isEmpty() {
        return this.type == TileType.EMPTY && this.occupant == null; 
    }

    /**
     * Retourne la particule occupant la tuile.
     *
     * @return la particule occupant la tuile, ou null si aucune
     */
    public Particule getOccupant() {
        return occupant;
    }

    /**
     * Définit la particule occupant la tuile.
     *
     * @param occupant la particule à définir
     */
    public void setOccupant(Particule occupant) {
        this.occupant = occupant;   
        this.type = (occupant != null) ? TileType.OCCUPIED : TileType.EMPTY;
    }
    
    /**
     * Vide la tuile en supprimant toute particule et en la définissant comme vide.
     */
    public void clear() {
        this.occupant = null;
        this.type = TileType.EMPTY;
    }


    /**
     * Vérifie si la tuile est marchable pour un joueur donné lors du calcul du gradient.
     * <p>
     * Une tuile est marchable si :
     * <ul>
     *   <li>elle est vide ;</li>
     *   <li>ou elle est occupée par une particule ennemie.</li>
     * </ul>
     * Les murs et les particules alliées bloquent la progression.
     *
     * @param player le joueur pour lequel on vérifie la marchabilité
     * @return {@code true} si la tuile est marchable, {@code false} sinon
     */
    public boolean isWalkableForGradient(Player player){

        // Mur : non marchable
        if (!this.isNotWall()) {
            return false;
        }

        // Vide : marchable
        if (this.isEmpty()) {
            return true;
        }

        // Occupée : marchable seulement si particule ennemie
        Particule particule = this.getOccupant();
        return particule != null && particule.getTeam() != player.getTeamColor();
    }

}