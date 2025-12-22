package game.model;

import java.awt.Point;

/**
 * Représente un soldat dans le jeu Liquid War.
 * <p>
 * Chaque soldat appartient à une équipe (team), possède une énergie et se trouve à une
 * position spécifique sur la carte. Cette classe fournit des méthodes pour gérer
 * l'énergie, vérifier si le soldat est vivant et changer d'équipe.
 * </p>
 *
 * @param <C> le type représentant la couleur/équipe du soldat
 */
public class Particule {

    private int energy; 
    private TeamColor team; 
    private Point currentPosition; 

    /**
     * Initialise un soldat avec son énergie, son équipe et sa position.
     *
     * @param energy          l'énergie initiale du soldat
     * @param team            l'équipe du soldat
     * @param currentPosition la position actuelle du soldat sur la carte
     */
    public Particule(int energy, TeamColor team, Point currentPosition) {
        this.energy = energy;
        this.team = team;
        this.currentPosition = currentPosition;
    }

    /**
     * Retourne l'énergie du soldat.
     *
     * @return l'énergie actuelle
     */
    public int getEnergy() {
        return energy;
    }

    /**
     * Retourne l'équipe du soldat.
     *
     * @return l'équipe
     */
    public TeamColor getTeam() {
        return team;
    }

    /**
     * Retourne la position actuelle du soldat.
     *
     * @return la position
     */
    public Point getCurrentPosition() {
        return currentPosition;
    }

    /**
     * Définit l'énergie du soldat.
     *
     * @param energy la nouvelle énergie
     */
    public void setEnergy(int energy) {
        this.energy = energy;
    }

    /**
     * Définit l'équipe du soldat.
     *
     * @param team la nouvelle équipe
     */
    public void setTeam(TeamColor team) {
        this.team = team;
    }

    /**
     * Définit la position actuelle du soldat.
     *
     * @param currentPosition la nouvelle position
     */
    public void setCurrentPosition(Point currentPosition) {
        this.currentPosition = currentPosition;
    }

    /**
     * Diminue l'énergie du soldat d'un montant donné.
     *
     * @param amount le montant à soustraire
     */
    public void decreaseEnergy(int amount) {
        this.energy -= amount; 
    }

    /**
     * Augmente l'énergie du soldat d'un montant donné.
     *
     * @param amount le montant à ajouter
     */
    public void increaseEnergy(int amount) {
        this.energy += amount; 
    }

    /**
     * Vérifie si le soldat est encore vivant.
     *
     * @return true si l'énergie est supérieure à 0, false sinon
     */
    public boolean isAlive() {
        return this.energy > 0;
    }

    /**
     * Convertit le soldat vers une nouvelle équipe.
     *
     * @param newTeam l'équipe vers laquelle le soldat est converti
     */
    public void convertTo(TeamColor newTeam) {
        this.team = newTeam; 
    }
}
