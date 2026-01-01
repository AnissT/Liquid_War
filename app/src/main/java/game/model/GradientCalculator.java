package game.model;

import java.awt.Point;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Classe pour calculer le gradient (distance à la cible) pour une équipe.
 */
public final class GradientCalculator {

    /** Classe utilitaire : pas d'instances. */
    private GradientCalculator() {}
    
    /**
     * Calcule le gradient pour une équipe à partir de sa cible.
     * 
     * @param map La carte de jeu.
     * @param player Le joueur dont on veut calculer le gradient vers sa cible.
     * @return Une matrice d'entiers représentant le gradient de chaque case.
     *         ∞ (Integer.MAX_VALUE) signifie obstacle ou inaccessible: un mur ou bien une particule de la même équipe.
     */

    public static  int[][] calculateGradient(GameMap map , Player player){

        if (!map.cursorAtValidPosition(player)) {
            throw new IllegalArgumentException("Cible hors carte !");
        } 
    

        int width = map.getWidth();
        int height = map.getHeight();
        int[][] gradient = new int[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                gradient[y][x] = Integer.MAX_VALUE;
            }
        }

        Point target = player.getTarget() ; 
        Queue<Point> queue = new LinkedList<>() ; 
        gradient[target.y][target.x] = 0 ; 
        queue.add(target) ; 

        int[] dx = {0 , 0 , -1, 1 } ;
        int[] dy = {-1, 1 , 0, 0 } ;

        while(!queue.isEmpty()){

            Point current = queue.poll() ;
            int currentDistance = gradient[current.y][current.x] ; 

            for (int i = 0; i < 4; i++) {

                int nx = current.x + dx[i];
                int ny = current.y + dy[i];

                Point temPoint = new Point(nx, ny) ; 

                if (map.isInsideMap(temPoint)) {

                    Tile neighbor = map.getTileAt(temPoint);

                    if ( neighbor.isWalkableForGradient(player) && gradient[ny][nx] == Integer.MAX_VALUE) {
                        gradient[ny][nx] = currentDistance + 1;
                        queue.add(temPoint);
                    }
                }
            }


        }

        return gradient ; 
    }

}
