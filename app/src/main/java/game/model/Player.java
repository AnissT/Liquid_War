package game.model;

import java.util.Set;
import java.awt.Point;
import java.util.HashSet; 

/**
 * Représente un joueur dans le jeu Liquid War.
 * <p>
 * Chaque joueur possède une équipe de particules (Particule), un objectif (target)   
 * qu'il peut déplacer librement sur la carte, ainsi qu'une couleur d'équipe. La classe fournit des méthodes pour 
 * gérer l'équipe et accéder/modifier la cible.
 * </p>
 */
public class Player {

    private Set<Particule> team; 
    private Point target; 
    private TeamColor teamColor;

    

    /**
     * Initialise un joueur avec une équipe vide et une cible à la position (0,0).
     */
    public Player() {
        this.team = new HashSet<>(); 
        this.target = new Point(0,0); 
        this.teamColor = null;
    }

    /**
     * Retourne l'ensemble des particules appartenant au joueur.
     *
     * @return l'ensemble des particules
     */
    public Set<Particule> getTeam() {
        return team;
    }

    /**
     * Retourne la position actuelle de la cible du joueur.
     *
     * @return la position de la cible
     */
    public Point getTarget() {
        return target;
    }

    /**
     * Modifie l'ensemble des particules du joueur.
     *
     * @param team le nouvel ensemble de particules
     */
    public void setTeam(Set<Particule> team) {
        this.team = team;
    }

    /**
     * Modifie la position de la cible du joueur.
     *
     * @param target la nouvelle position de la cible
     */
    public void setTarget(Point target) {
        this.target = target;
    }

    /**
     * Ajoute une particule à l'équipe du joueur.
     *
     * @param particule la particule à ajouter
     */
    public void addParticule(Particule particule) {
        if (particule.getTeam() != this.teamColor) {
            particule.setTeam(this.teamColor); 
        }
        this.team.add(particule); 
    }   

    /**
     * Supprime une particule de l'équipe du joueur.
     *
     * @param particule la particule à supprimer
     */
    public void removeParticule(Particule particule) {
        this.team.remove(particule); 
    }

    /**
     * Retourne la couleur de l'équipe du joueur.
     *
     * @return la couleur de l'équipe
     */ 
    public TeamColor getTeamColor() {
        return teamColor;
    }

    /**
     * Modifie la couleur de l'équipe du joueur.
     *
     * @param teamColor la nouvelle couleur de l'équipe
     */
    public void setTeamColor(TeamColor teamColor) {
        this.teamColor = teamColor;
    }

    /**
     * Vérifie que toutes les particules de l'équipe correspondent à la couleur d'équipe du joueur.
     *
     * @return true si toutes les particules sont cohérentes avec la couleur d'équipe, false sinon
     */
    public boolean checkTeamConsistency() {
    for (Particule p : team) {
        if (p.getTeam() != this.teamColor) return false;
    }
    return true;
}


    
}