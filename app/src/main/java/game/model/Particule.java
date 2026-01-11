package game.model;

import java.awt.Point;

/**
 * Représente un Particule dans le jeu Liquid War.
 * <p>
 * Chaque Particule appartient à une équipe ({@link TeamColor}), possède une énergie et se trouve à une
 * position spécifique sur la carte. Cette classe fournit des méthodes pour gérer
 * l'énergie, vérifier si le Particule est vivant et changer d'équipe.
 * </p>
 */
public final class Particule {

    private int energy; 
    private TeamColor team; 
    private Point currentPosition; 

    /**
     * Initialise un Particule avec son énergie, son équipe et sa position.
     *
     * @param energy          l'énergie initiale du Particule
     * @param team            l'équipe du Particule
     * @param currentPosition la position actuelle du Particule sur la carte
     */
    public Particule(int energy, TeamColor team, Point currentPosition) {
        this.energy = energy;
        this.team = team;
        this.currentPosition = currentPosition;
    }

    /**
     * Retourne l'énergie du Particule.
     *
     * @return l'énergie actuelle
     */
    public int getEnergy() {
        return energy;
    }

    /**
     * Retourne l'équipe du Particule.
     *
     * @return l'équipe
     */
    public TeamColor getTeam() {
        return team;
    }

    /**
     * Retourne la position actuelle du Particule.
     *
     * @return la position
     */
    public Point getCurrentPosition() {
        return currentPosition;
    }

    /**
     * Définit l'énergie du Particule.
     *
     * @param energy la nouvelle énergie
     */
    public void setEnergy(int energy) {
        this.energy = energy;
    }

    /**
     * Définit l'équipe du Particule.
     *
     * @param team la nouvelle équipe
     */
    public void setTeam(TeamColor team) {
        this.team = team;
    }

    /**
     * Définit la position actuelle du Particule.
     *
     * @param currentPosition la nouvelle position
     */
    public void setCurrentPosition(Point currentPosition) {
        this.currentPosition = currentPosition;
    }

    /**
     * Diminue l'énergie du Particule d'un montant donné.
     *
     * @param amount le montant à soustraire
     */
    public void decreaseEnergy(int amount) {
        this.energy -= amount; 
    }

    /**
     * Augmente l'énergie du Particule d'un montant donné.
     *
     * @param amount le montant à ajouter
     */
    public void increaseEnergy(int amount) {
        this.energy += amount; 
    }

    /**
     * Vérifie si le Particule est encore vivant.
     *
     * @return {@code true} si l'énergie est supérieure à 0, {@code false} sinon
     */
    public boolean isAlive() {
        return this.energy > 0;
    }

    /**
     * Convertit le Particule vers une nouvelle équipe.
     *
     * @param newTeam l'équipe vers laquelle le Particule est converti
     */
    public void convertTo(TeamColor newTeam) {
        this.team = newTeam; 
    }
}
