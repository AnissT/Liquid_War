package game.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente la carte du jeu Liquid War.
 * <p>
 * La carte est une grille de tuiles (Tile), chacune ayant un type (vide, mur, occupée)
 * et une position. Cette classe fournit des méthodes pour accéder et modifier les tuiles,
 * vérifier si une position est libre ou valide, récupérer les tuiles voisines, et gérer les joueurs.
 * </p>
 */
public final class GameMap {
    private int width; 
    private int height; 
    private Tile[][] grid; 
    private List<Player> players;

    /**
     * Initialise une carte avec une largeur et une hauteur données.
     * Toutes les tuiles sont initialisées avec le type EMPTY.
     *
     * @param width  la largeur de la carte
     * @param height la hauteur de la carte
     */
    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Tile[width][height];
        this.players = new ArrayList<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = new Tile(new Point(x, y), TileType.EMPTY);
            }
        }
    }

    /**
     * Retourne la largeur de la carte.
     *
     * @return la largeur
     */
    public int getWidth() {
        return width;
    }

    /**
     * Retourne la hauteur de la carte.
     *
     * @return la hauteur
     */
    public int getHeight() {
        return height;
    }

    /**
     * Retourne la tuile située à la position spécifiée.
     *
     * @param position la position de la tuile
     * @return la tuile correspondante
     */
    public Tile getTileAt(Point position) {
        return grid[position.x][position.y];
    }

    /**
     * Modifie le type de la tuile à la position spécifiée.
     *
     * @param position la position de la tuile
     * @param type     le nouveau type de la tuile
     */
    public void setTileAt(Point position, TileType type) {
        grid[position.x][position.y].setType(type);
    }

    /**
     * Vérifie si une position est à l'intérieur des limites de la carte.
     *
     * @param position la position à vérifier
     * @return true si la position est valide, false sinon
     */
    public boolean isInsideMap(Point position) {
        return position.x >= 0 && position.x < width && position.y >= 0 && position.y < height;
    }

    /**
     * Vérifie si une tuile à la position donnée est libre (de type EMPTY et aucun occupant).
     *
     * @param position la position à vérifier
     * @return {@code true} si la tuile est libre, {@code false} sinon
     */
    public boolean isFree(Point position) {
        Tile tile = getTileAt(position); 
        return tile.isEmpty(); 
    }

    /**
     * Retourne la liste des tuiles voisines (haut, bas, gauche, droite) d'une position donnée.
     * Les tuiles en dehors de la carte sont exclues.
     * <p>
     * Ordre des voisins renvoyés : droite, gauche, bas, haut.
     * </p>
     *
     * @param c la position dont on veut les voisins
     * @return la liste des tuiles voisines
     */
    public List<Tile> getNeighbors(Point c) {
        List<Tile> neighbors = new ArrayList<>();

        int[][] directions = {
            { 1, 0 },  // droite
            { -1, 0 }, // gauche
            { 0, 1 },  // bas
            { 0, -1 }  // haut
        };

        for (int[] d : directions) {
            int nx = c.x + d[0];
            int ny = c.y + d[1];

            if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                neighbors.add(grid[nx][ny]);
            }
        }

        return neighbors;
    }

    /**
     * Vérifie si la cible du joueur se trouve à une position valide sur la carte.
     *
     * @param player le joueur dont la cible est vérifiée
     * @return true si la cible est à l'intérieur de la carte, false sinon
     */
    public boolean cursorAtValidPosition(Player player) {
        Point target = player.getTarget();
        return isInsideMap(target);
    }

    /**
     * Retourne la liste des joueurs présents sur la carte.
     *
     * @return la liste des joueurs
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Définit la liste des joueurs présents sur la carte.
     *
     * @param players la liste de joueurs à définir
     */
    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    /**
     * Ajoute un joueur à la carte.
     *
     * @param player le joueur à ajouter
     */
    public void addPlayer(Player player) {
        this.players.add(player);
    }

    /**
     * Retire un joueur de la carte.
     *
     * @param player le joueur à retirer
     */
    public void removePlayer(Player player) {
        this.players.remove(player);
    }
}


