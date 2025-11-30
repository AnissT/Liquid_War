package game.model;

import java.util.Set;
import java.awt.Point;
import java.util.HashSet; 

/**
 * Représente un joueur dans le jeu Liquid War.
 * <p>
 * Chaque joueur possède une équipe de soldats (Soldier) et un objectif (target) 
 * qu'il peut déplacer librement sur la carte. La classe fournit des méthodes pour 
 * gérer l'équipe et accéder/modifier la cible.
 * </p>
 */
public class Player {

    private Set<Soldier> team; 
    private Point target; 

    /**
     * Initialise un joueur avec une équipe vide et une cible à la position (0,0).
     */
    public Player() {
        this.team = new HashSet<>(); 
        this.target = new Point(0,0); 
    }

    /**
     * Retourne l'ensemble des soldats appartenant au joueur.
     *
     * @return l'ensemble des soldats
     */
    public Set<Soldier> getTeam() {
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
     * Modifie l'ensemble des soldats du joueur.
     *
     * @param team le nouvel ensemble de soldats
     */
    public void setTeam(Set<Soldier> team) {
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
     * Ajoute un soldat à l'équipe du joueur.
     *
     * @param soldier le soldat à ajouter
     */
    public void addSoldier(Soldier soldier) {
        this.team.add(soldier); 
    }   

    /**
     * Supprime un soldat de l'équipe du joueur.
     *
     * @param soldier le soldat à supprimer
     */
    public void removeSoldier(Soldier soldier) {
        this.team.remove(soldier); 
    }
    
}